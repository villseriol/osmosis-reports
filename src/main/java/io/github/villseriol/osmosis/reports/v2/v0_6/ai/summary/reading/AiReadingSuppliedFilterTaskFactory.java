// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.reading;

import org.openstreetmap.osmosis.core.pipeline.common.TaskConfiguration;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManager;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.pipeline.v0_6.SinkSourceManager;

import io.github.villseriol.osmosis.reports.v2.v0_6.filter.FilterTask;


public class AiReadingSuppliedFilterTaskFactory extends TaskManagerFactory {
    private static final String FILTER = "/filters/ai-reading-supplied.janino";

    /**
     * Creates the filter task this factory runs.
     *
     * @return a new filter task
     */
    public static FilterTask createFilter() {
        return FilterTask.fromResource(FILTER);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    protected TaskManager createTaskManagerImpl(TaskConfiguration taskConfig) {
        return new SinkSourceManager(taskConfig.getId(), createFilter(), taskConfig.getPipeArgs());
    }
}
