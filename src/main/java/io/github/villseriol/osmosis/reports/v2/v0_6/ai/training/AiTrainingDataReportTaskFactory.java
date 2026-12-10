// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.nio.file.Path;

import org.openstreetmap.osmosis.core.pipeline.common.TaskConfiguration;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManager;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.pipeline.v0_6.SinkManager;

import io.github.villseriol.osmosis.reports.v2.v0_6.shared.ReportFileFormat;


public class AiTrainingDataReportTaskFactory extends TaskManagerFactory {
    /**
     * {@inheritDoc}
     */
    @Override
    protected TaskManager createTaskManagerImpl(TaskConfiguration taskConfig) {
        String format = getStringArgument(taskConfig, "format", ReportFileFormat.JSON.getFormat());
        ReportFileFormat reportFileFormat = ReportFileFormat.fromFormat(format);

        String output = getStringArgument(taskConfig, "output",
                "ai-training-data-report." + reportFileFormat.getFormat());
        Path outputPath = Path.of(output);

        return new SinkManager(taskConfig.getId(), new AiTrainingDataReportTask(reportFileFormat, outputPath),
                taskConfig.getPipeArgs());
    }
}
