// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.OsmosisRuntimeException;
import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util.OsmosisRomanizeUtil;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util.OsmosisTagUtil;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer.AiTrainingDataReportCsv;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer.AiTrainingDataReportJson;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer.AiTrainingDataReportXlsx;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.ReportFileFormat;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;
import io.github.villseriol.osmosis.romanize.v0_6.unicode.Unimap;


public class AiTrainingDataReportTask implements Sink {
    private static final Logger LOG = Logger.getLogger(AiTrainingDataReportTask.class.getName());

    private static final String TRANSLITERATION_CONFIG = "/oss-topojapan-romanize-config.xml";

    // Salt for the verification split. Changing it reshuffles every name
    // between the training and verification sets.
    private static final String SPLIT_SALT = "ja-reading-v1";

    // Names whose hash falls below VERIFICATION_BUCKETS out of SPLIT_BUCKETS go
    // to verification: 50 in 1000, or 5%.
    private static final long SPLIT_BUCKETS = 1000L;

    private static final long VERIFICATION_BUCKETS = 50L;

    private final WhitelistedTags readingTags;

    private final WhitelistedTags determinantTags;

    private final ReportFileFormat reportFileFormat;

    private final Path outputPath;

    private final Unimap transliteration;

    private final AiTrainingDataReportModel model = new AiTrainingDataReportModel();

    public AiTrainingDataReportTask(final WhitelistedTags readingTags, final WhitelistedTags determinantTags,
            final ReportFileFormat reportFileFormat, final Path outputPath) {
        this.readingTags = readingTags;
        this.determinantTags = determinantTags;
        this.reportFileFormat = reportFileFormat;
        this.outputPath = outputPath;
        this.transliteration = OsmosisRomanizeUtil.createTransliterator(TRANSLITERATION_CONFIG);
    }


    /**
     * Decides whether a name belongs to the verification set rather than the
     * training set.
     *
     * <p>
     * The split is deterministic: the NFKC-normalized, stripped name is hashed
     * with SHA-256 under a fixed salt, so the same name always lands in the
     * same set, across runs and across entities that share the name.
     *
     * @param name the name to place
     * @return true if the name belongs to the verification set
     */
    private static boolean isVerificationRecord(final String name) {
        String key = Normalizer.normalize(name, Normalizer.Form.NFKC).strip();

        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new OsmosisRuntimeException("SHA-256 is not available", e);
        }

        byte[] hash = digest.digest((SPLIT_SALT + key).getBytes(StandardCharsets.UTF_8));
        long value = ByteBuffer.wrap(hash).getLong() & Long.MAX_VALUE;

        return value % SPLIT_BUCKETS < VERIFICATION_BUCKETS;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void initialize(Map<String, Object> metaData) {
        LOG.log(Level.FINE, "initialize");
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void process(EntityContainer entityContainer) {
        Entity entity = entityContainer.getEntity();

        long id = entity.getId();
        String type = switch (entity.getType()) {
        case Node -> "N";
        case Way -> "W";
        case Relation -> "R";
        case Bound -> "B";
        };

        Tag determinant = OsmosisTagUtil.findFirstMatch(entity, determinantTags);

        String name = entity.getTags().stream().filter(tag -> "name".equals(tag.getKey())).map(Tag::getValue)
                .findFirst().orElse(null);

        if (name == null || name.isBlank()) {
            return;
        }

        Tag reading = OsmosisTagUtil.findFirstMatch(entity, readingTags);

        String readingValue = transliteration.action(reading.getValue());

        String prediction = transliteration.action(name);

        String determinantField = determinant.getKey() + "=" + determinant.getValue();

        AiTrainingDataReportRecord record = new AiTrainingDataReportRecord(id, type, determinantField, name,
                readingValue, prediction);

        if (isVerificationRecord(name)) {
            model.addVerificationRecord(record);
        } else {
            model.addTrainingRecord(record);
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void complete() {
        LOG.log(Level.FINE, "complete");

        IsReportWriter writer = switch (reportFileFormat) {
        case JSON -> new AiTrainingDataReportJson(model);
        case CSV -> new AiTrainingDataReportCsv(model);
        case XLSX -> new AiTrainingDataReportXlsx(model);
        default -> throw new OsmosisRuntimeException("Unsupported report format: " + reportFileFormat.getFormat());
        };

        try {
            writer.save(outputPath);
        } catch (IOException e) {
            throw new OsmosisRuntimeException("Failed to write report " + outputPath, e);
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void close() {
        LOG.log(Level.FINE, "close");
    }
}
