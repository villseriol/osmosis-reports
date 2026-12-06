// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.filter;

import java.nio.file.Path;

import org.openstreetmap.osmosis.core.pipeline.common.TaskConfiguration;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManager;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.pipeline.v0_6.SinkSourceManager;


public class FilterTaskFactory extends TaskManagerFactory {
    /**
     * {@inheritDoc}
     */
    @Override
    protected TaskManager createTaskManagerImpl(TaskConfiguration taskConfig) {
        Path scriptPath = Path.of(getStringArgument(taskConfig, "script"));

        return new SinkSourceManager(taskConfig.getId(), new FilterTask(scriptPath), taskConfig.getPipeArgs());
    }
}
