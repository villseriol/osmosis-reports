// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.OsmosisRuntimeException;
import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util.OsmosisRomanizeUtil;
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
        this.transliteration = OsmosisRomanizeUtil.createReadingPredictor(TRANSLITERATION_CONFIG);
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

        Tag determinant = findFirstMatch(entity, determinantTags);

        if (determinant == null || determinant.getValue().isBlank()) {
            return;
        }

        String name = entity.getTags().stream().filter(tag -> "name".equals(tag.getKey())).map(Tag::getValue)
                .findFirst().orElse(null);

        if (name == null || name.isBlank()) {
            return;
        }

        Tag reading = findFirstMatch(entity, readingTags);

        if (reading == null || reading.getValue().isBlank()) {
            return;
        }

        String prediction = transliteration.action(name);

        String determinantField = determinant.getKey() + "=" + determinant.getValue();

        AiTrainingDataReportRecord record = new AiTrainingDataReportRecord(id, type, determinantField, name,
                reading.getValue(), prediction);

        model.addRecord(record);
    }


    /**
     * Finds the entity's tag that comes first in the whitelist order. When two
     * tags share an order, the first in the entity's tag list wins.
     *
     * @param entity the entity to search
     * @param whitelist the tags to look for, in priority order
     * @return the matching tag, or null if none is whitelisted
     */
    private static Tag findFirstMatch(Entity entity, WhitelistedTags whitelist) {
        Tag match = null;
        int matchOrder = Integer.MAX_VALUE;

        for (Tag tag : entity.getTags()) {
            int order = whitelist.getMatchOrder(tag.getKey());

            if (order >= 0 && order < matchOrder) {
                match = tag;
                matchOrder = order;
            }
        }

        return match;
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
