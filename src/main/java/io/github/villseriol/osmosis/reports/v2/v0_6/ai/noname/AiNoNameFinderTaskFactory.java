// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.noname;

import org.openstreetmap.osmosis.core.pipeline.common.TaskConfiguration;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManager;
import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.pipeline.v0_6.SinkSourceManager;


public class AiNoNameFinderTaskFactory extends TaskManagerFactory {
    /**
     * {@inheritDoc}
     */
    @Override
    protected TaskManager createTaskManagerImpl(TaskConfiguration taskConfig) {
        return new SinkSourceManager(taskConfig.getId(), new AiNoNameFinderTask(), taskConfig.getPipeArgs());
    }
}
