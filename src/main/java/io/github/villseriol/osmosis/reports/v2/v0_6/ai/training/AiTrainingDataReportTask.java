// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.nio.file.Path;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;

import io.github.villseriol.osmosis.reports.v2.v0_6.shared.ReportFileFormat;


public class AiTrainingDataReportTask implements Sink {
    private static final Logger LOG = Logger.getLogger(AiTrainingDataReportTask.class.getName());

    private final ReportFileFormat reportFileFormat;

    private final Path outputPath;

    public AiTrainingDataReportTask(final ReportFileFormat reportFileFormat, final Path outputPath) {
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
        // TODO: collect training data from entityContainer.getEntity()
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void complete() {
        LOG.log(Level.FINE, "complete");
        // TODO: write the collected training data
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void close() {
        LOG.log(Level.FINE, "close");
    }
}
