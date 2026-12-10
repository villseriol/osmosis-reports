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

    private final WhitelistedTags whitelistedTags;

    private final ReportFileFormat reportFileFormat;

    private final Path outputPath;

    private final Unimap transliteration;

    private final AiTrainingDataReportModel model = new AiTrainingDataReportModel();

    public AiTrainingDataReportTask(final WhitelistedTags whitelistedTags, final ReportFileFormat reportFileFormat,
            final Path outputPath) {
        this.whitelistedTags = whitelistedTags;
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

        // The determinant is the whitelisted tag that comes first in the
        // whitelist order.
        Tag determinant = null;
        int determinantOrder = Integer.MAX_VALUE;

        for (Tag tag : entity.getTags()) {
            int order = whitelistedTags.getMatchOrder(tag.getKey());

            if (order >= 0 && order < determinantOrder) {
                determinant = tag;
                determinantOrder = order;
            }
        }

        if (determinant == null) {
            return;
        }

        Tag name = null;

        for (Tag tag : entity.getTags()) {
            if ("name".equals(tag.getKey())) {
                name = tag;
                break;
            }
        }

        if (name == null) {
            return;
        }

        String prediction = transliteration.action(name.getValue());

        AiTrainingDataReportRecord record = new AiTrainingDataReportRecord(id, type, determinant.getKey(),
                name.getValue(), determinant.getValue(), prediction);

        model.addRecord(record);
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
