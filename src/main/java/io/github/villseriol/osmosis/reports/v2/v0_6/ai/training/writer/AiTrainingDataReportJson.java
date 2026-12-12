// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportModel;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportRecord;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util.TrainingDataUtil;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;
import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;


/**
 * Writes the training and verification sets to one JSON file, as {"training":
 * [...], "verification": [...]}, where each list holds {"input", "target"}
 * entries.
 */
public class AiTrainingDataReportJson implements IsReportWriter {
    private final AiTrainingDataReportModel model;

    private final JsonMapper mapper = JsonMapper.builder().disable(StreamWriteFeature.AUTO_CLOSE_TARGET)
            .enable(SerializationFeature.INDENT_OUTPUT).build();

    public AiTrainingDataReportJson(final AiTrainingDataReportModel model) {
        this.model = model;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void save(OutputStream out) throws IOException {
        // Insertion-ordered so training is written before verification.
        // Training hints are blanked where kakasi is already right;
        // verification
        // hints are kept, as the model would see them in use.
        Map<String, List<Entry>> sets = new LinkedHashMap<>();
        sets.put("training", toEntries(model.getTrainingRecords(), TrainingDataUtil::toTrainingInputParameter));
        sets.put("verification",
                toEntries(model.getVerificationRecords(), TrainingDataUtil::toVerificationInputParameter));

        mapper.writeValue(out, sets);
    }


    /**
     * Converts one set of records to entries.
     *
     * @param records the records to convert
     * @param toInput converts a record to its input text
     * @return the entries, in the same order
     */
    private static List<Entry> toEntries(final Set<AiTrainingDataReportRecord> records,
            final Function<AiTrainingDataReportRecord, String> toInput) {
        List<Entry> entries = new ArrayList<>(records.size());
        for (AiTrainingDataReportRecord record : records) {
            entries.add(new Entry(toInput.apply(record), TrainingDataUtil.toOutputParameter(record)));
        }

        return entries;
    }

    /**
     * One entry of the training data: the text given to the model and the text
     * it should produce.
     *
     * @param input the input text
     * @param target the target text
     */
    private record Entry(String input, String target) {
    }
}
