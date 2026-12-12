import argparse
import json
import sys
from importlib.resources import files
from pathlib import Path
from typing import cast

from datasets import load_dataset
from jsonschema import Draft202012Validator
from referencing import Registry, Resource
from torch.utils.data import Dataset as TorchDataset
from transformers import (
    AutoModelForSeq2SeqLM,
    AutoTokenizer,
    DataCollatorForSeq2Seq,
    Seq2SeqTrainer,
    Seq2SeqTrainingArguments,
)

BASE_MODEL = "google/byt5-small"

# ByT5 works on UTF-8 bytes, so these limits are in bytes: a kana or kanji is
# three bytes, so 256 holds a name of about 85 Japanese characters.
MAX_INPUT_LENGTH = 256
MAX_TARGET_LENGTH = 128

# Schemas packaged under data/. The first describes a whole data file; it
# refers to the second, which describes one record, by its $id.
DATA_SCHEMA = "training-data.schema.json"
RECORD_SCHEMA = "training-record.schema.json"

# How many schema errors to report per file before giving up on listing them.
MAX_REPORTED_ERRORS = 20


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        prog="oss-topojapan-ai-training",
        description="Train the reading prediction model.",
    )
    parser.add_argument(
        "--training-data",
        type=Path,
        required=True,
        help="path to the training data",
    )
    parser.add_argument(
        "--verification-data",
        type=Path,
        required=True,
        help="path to the verification data",
    )
    parser.add_argument(
        "--output-dir",
        type=Path,
        required=True,
        help="directory to write the trained model to",
    )
    return parser.parse_args(argv)


def create_validator() -> Draft202012Validator:
    """Build a validator for a whole data file from the packaged schemas."""
    data_dir = files(__package__).joinpath("data")
    schemas = {
        name: json.loads(data_dir.joinpath(name).read_text(encoding="utf-8"))
        for name in (DATA_SCHEMA, RECORD_SCHEMA)
    }

    # The registry resolves the data schema's $ref to the record schema
    # locally, by $id, instead of fetching it.
    registry = Registry().with_resources(
        (schema["$id"], Resource.from_contents(schema)) for schema in schemas.values()
    )

    return Draft202012Validator(schemas[DATA_SCHEMA], registry=registry)


def validate_data_file(validator: Draft202012Validator, path: Path) -> list[str]:
    """Return the problems found in a data file; empty if it is valid."""
    try:
        with path.open(encoding="utf-8") as f:
            document = json.load(f)
    except OSError as e:
        return [f"cannot read the file: {e.strerror}"]
    except json.JSONDecodeError as e:
        return [f"not valid JSON: {e}"]
    except UnicodeDecodeError as e:
        return [f"not valid UTF-8: {e}"]

    problems = []
    for error in validator.iter_errors(document):
        if len(problems) == MAX_REPORTED_ERRORS:
            problems.append("... further errors not shown")
            break
        location = error.json_path
        problems.append(f"{location}: {error.message}")

    return problems


def validate_data_files(paths: dict[str, Path]) -> None:
    """Validate every data file, exiting with the problems if any fail."""
    validator = create_validator()

    failed = False
    for option, path in paths.items():
        problems = validate_data_file(validator, path)
        if problems:
            failed = True
            print(f"{option} {path} is invalid:", file=sys.stderr)
            for problem in problems:
                print(f"  {problem}", file=sys.stderr)

    if failed:
        sys.exit(1)


def main() -> None:
    args = parse_args()

    # Checked before the model is loaded, so a bad file fails in seconds
    # rather than after the model download.
    validate_data_files(
        {
            "--training-data": args.training_data,
            "--verification-data": args.verification_data,
        }
    )

    tok = AutoTokenizer.from_pretrained(BASE_MODEL)
    model = AutoModelForSeq2SeqLM.from_pretrained(BASE_MODEL)

    # Each file is a JSON list of {"input", "target"} records, as described by
    # the data/training-data.schema.json resource of this package.
    ds = load_dataset(
        "json",
        data_files={
            "train": str(args.training_data),
            "dev": str(args.verification_data),
        },
    )

    def prep(batch):
        x = tok(batch["input"], max_length=MAX_INPUT_LENGTH, truncation=True)
        x["labels"] = tok(
            text_target=batch["target"],
            max_length=MAX_TARGET_LENGTH,
            truncation=True,
        )["input_ids"]
        return x

    ds = ds.map(prep, batched=True, remove_columns=["input", "target"])

    training_args = Seq2SeqTrainingArguments(
        output_dir=str(args.output_dir),
        optim="adafactor",
        learning_rate=1e-3,  # the usual T5 recipe
        per_device_train_batch_size=8,
        gradient_accumulation_steps=8,
        gradient_checkpointing=True,
        num_train_epochs=5,
        eval_strategy="epoch",
        save_strategy="epoch",
        predict_with_generate=True,
        generation_max_length=MAX_TARGET_LENGTH,
        load_best_model_at_end=True,
    )

    trainer = Seq2SeqTrainer(
        model=model,
        args=training_args,
        train_dataset=ds["train"],
        # eval_dataset is typed as a torch Dataset only, though the trainer
        # takes a Hugging Face Dataset at runtime as train_dataset does.
        eval_dataset=cast(TorchDataset, ds["dev"]),
        data_collator=DataCollatorForSeq2Seq(tok, model),
        processing_class=tok,
    )
    trainer.train()

    # Checkpoints are kept in per-epoch subdirectories; the best one, loaded
    # back at the end, is saved with its tokenizer at the top of the output
    # directory so it can be loaded from there directly.
    trainer.save_model()


if __name__ == "__main__":
    main()
