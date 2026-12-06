// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.OsmosisRuntimeException;
import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.writers.AiNoNameReportCsv;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.writers.AiNoNameReportJson;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.writers.AiNoNameReportYaml;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.ReportFileFormat;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;


public class AiNoNameReportTask implements Sink {
    private static final Logger LOG = Logger.getLogger(AiNoNameReportTask.class.getName());

    private final WhitelistedTags whitelistedTags;

    private final ReportFileFormat reportFileFormat;

    private final Path outputPath;

    private final Map<String, Map<String, Long>> occurrences = new HashMap<>();

    public AiNoNameReportTask(final WhitelistedTags whitelistedTags, final ReportFileFormat reportFileFormat,
            final Path outputPath) {
        this.whitelistedTags = whitelistedTags;
        this.reportFileFormat = reportFileFormat;
        this.outputPath = outputPath;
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
        for (Tag tag : entityContainer.getEntity().getTags()) {
            if (whitelistedTags.isMatch(tag.getKey())) {
                continue;
            }

            occurrences.computeIfAbsent(tag.getKey(), key -> new HashMap<>()).merge(tag.getValue(), 1L, Long::sum);
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void complete() {
        LOG.log(Level.FINE, "complete");

        IsReportWriter writer = switch (reportFileFormat) {
        case JSON -> new AiNoNameReportJson(occurrences);
        case YAML -> new AiNoNameReportYaml(occurrences);
        case CSV -> new AiNoNameReportCsv(occurrences);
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
