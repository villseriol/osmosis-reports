// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname;

import java.nio.file.Path;

import org.openstreetmap.osmosis.core.pipeline.common.TaskConfiguration;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManager;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.pipeline.v0_6.SinkManager;

import io.github.villseriol.osmosis.reports.v2.v0_6.filter.FilterTask;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.OsmosisHelper;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.ReportFileFormat;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;


public class AiNoNameReportTaskFactory extends TaskManagerFactory {
    private static final String AI_NO_NAME_FILTER = "/filters/ai-no-name.janino";

    /**
     * {@inheritDoc}
     */
    @Override
    protected TaskManager createTaskManagerImpl(TaskConfiguration taskConfig) {
        String tags = getStringArgument(taskConfig, "tags", "*");
        WhitelistedTags whitelistedTags = OsmosisHelper.parseWhitelistedTags(tags);

        String format = getStringArgument(taskConfig, "format", ReportFileFormat.JSON.getFormat());
        ReportFileFormat reportFileFormat = ReportFileFormat.fromFormat(format);

        String output = getStringArgument(taskConfig, "output", "ai-no-name-report." + reportFileFormat.getFormat());
        Path outputPath = Path.of(output);

        FilterTask filter = FilterTask.fromResource(AI_NO_NAME_FILTER);
        filter.setSink(new AiNoNameReportTask(whitelistedTags, reportFileFormat, outputPath));

        return new SinkManager(taskConfig.getId(), filter, taskConfig.getPipeArgs());
    }
}
