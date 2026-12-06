// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2;

import java.util.HashMap;
import java.util.Map;

import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.plugin.PluginLoader;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.name.AiNameReportTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.frequency.all.AllCharacterGroupFrequencyReportTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.frequency.group.CharacterGroupFrequencyReportTaskFactory;


public class CreateReportPluginLoader implements PluginLoader {
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, TaskManagerFactory> loadTaskFactories() {
        AiNameReportTaskFactory aiNameFactory = new AiNameReportTaskFactory();
        AllCharacterGroupFrequencyReportTaskFactory allFrequencyFactory = new AllCharacterGroupFrequencyReportTaskFactory();
        CharacterGroupFrequencyReportTaskFactory groupFrequencyFactory = new CharacterGroupFrequencyReportTaskFactory();

        Map<String, TaskManagerFactory> tasks = new HashMap<String, TaskManagerFactory>();
        tasks.put("oss-cr-ai-name", aiNameFactory);
        tasks.put("oss-cr-ai-name-0.6", aiNameFactory);

        tasks.put("oss-create-ai-name-report", aiNameFactory);
        tasks.put("oss-create-ai-name-report-0.6", aiNameFactory);

        tasks.put("oss-cr-all-group-freq", allFrequencyFactory);
        tasks.put("oss-cr-all-group-freq-0.6", allFrequencyFactory);

        tasks.put("oss-create-all-character-group-frequency-report", allFrequencyFactory);
        tasks.put("oss-create-all-character-group-frequency-report-0.6", allFrequencyFactory);

        tasks.put("oss-cr-group-freq", groupFrequencyFactory);
        tasks.put("oss-cr-group-freq-0.6", groupFrequencyFactory);

        tasks.put("oss-create-character-group-frequency-report", groupFrequencyFactory);
        tasks.put("oss-create-character-group-frequency-report-0.6", groupFrequencyFactory);

        return tasks;
    }
}
