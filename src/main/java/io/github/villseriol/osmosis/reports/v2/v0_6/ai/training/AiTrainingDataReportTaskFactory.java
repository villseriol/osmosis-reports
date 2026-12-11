// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.nio.file.Path;

import org.openstreetmap.osmosis.core.pipeline.common.TaskConfiguration;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManager;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.pipeline.v0_6.SinkManager;

import io.github.villseriol.osmosis.reports.v2.v0_6.shared.OsmosisHelper;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.ReportFileFormat;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;


public class AiTrainingDataReportTaskFactory extends TaskManagerFactory {
    /**
     * {@inheritDoc}
     */
    @Override
    protected TaskManager createTaskManagerImpl(TaskConfiguration taskConfig) {
        String readingTags = getStringArgument(taskConfig, "readingTags", "name:ja-Hira,name:ja_kana,name:ja-Latn");
        WhitelistedTags readingWhitelist = OsmosisHelper.parseWhitelistedTags(readingTags);

        String determinantTags = getStringArgument(taskConfig, "determinantTags", "*");
        WhitelistedTags determinantWhitelist = OsmosisHelper.parseWhitelistedTags(determinantTags);

        String format = getStringArgument(taskConfig, "format", ReportFileFormat.JSON.getFormat());
        ReportFileFormat reportFileFormat = ReportFileFormat.fromFormat(format);

        String output = getStringArgument(taskConfig, "output",
                "ai-training-data-report." + reportFileFormat.getExtension());
        Path outputPath = Path.of(output);

        AiTrainingDataReportTask task = new AiTrainingDataReportTask(readingWhitelist, determinantWhitelist,
                reportFileFormat, outputPath);

        AiTrainingDataReportFilterTask filter = new AiTrainingDataReportFilterTask(determinantWhitelist,
                readingWhitelist);
        filter.setSink(task);

        return new SinkManager(taskConfig.getId(), filter, taskConfig.getPipeArgs());
    }
}
