// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2;

import java.util.HashMap;
import java.util.Map;

import org.openstreetmap.osmosis.core.pipeline.common.TaskManagerFactory;
import org.openstreetmap.osmosis.core.plugin.PluginLoader;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.named.AiNamedFilterTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.named.AiNamedReportTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.AiNoNameFilterTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.AiNoNameReportTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.reading.AiReadingSuppliedFilterTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.filter.FilterTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.frequency.all.AllCharacterGroupFrequencyReportTaskFactory;
import io.github.villseriol.osmosis.reports.v2.v0_6.frequency.group.CharacterGroupFrequencyReportTaskFactory;


public class CreateReportPluginLoader implements PluginLoader {
    /**
     * {@inheritDoc}
     */
    @Override
    public Map<String, TaskManagerFactory> loadTaskFactories() {
        AiNamedReportTaskFactory aiNamedFactory = new AiNamedReportTaskFactory();
        AiNoNameReportTaskFactory aiNoNameFactory = new AiNoNameReportTaskFactory();
        AiNamedFilterTaskFactory aiNamedFilterFactory = new AiNamedFilterTaskFactory();
        AiNoNameFilterTaskFactory aiNoNameFilterFactory = new AiNoNameFilterTaskFactory();
        AiReadingSuppliedFilterTaskFactory aiReadingSuppliedFilterFactory = new AiReadingSuppliedFilterTaskFactory();
        AiTrainingDataReportTaskFactory aiTrainingDataFactory = new AiTrainingDataReportTaskFactory();
        FilterTaskFactory filterFactory = new FilterTaskFactory();
        AllCharacterGroupFrequencyReportTaskFactory allFrequencyFactory = new AllCharacterGroupFrequencyReportTaskFactory();
        CharacterGroupFrequencyReportTaskFactory groupFrequencyFactory = new CharacterGroupFrequencyReportTaskFactory();

        Map<String, TaskManagerFactory> tasks = new HashMap<String, TaskManagerFactory>();
        tasks.put("oss-ai-named-report", aiNamedFactory);
        tasks.put("oss-ai-named-report-0.6", aiNamedFactory);

        tasks.put("oss-ai-no-name-report", aiNoNameFactory);
        tasks.put("oss-ai-no-name-report-0.6", aiNoNameFactory);

        tasks.put("oss-ai-named-filter", aiNamedFilterFactory);
        tasks.put("oss-ai-named-filter-0.6", aiNamedFilterFactory);

        tasks.put("oss-ai-no-name-filter", aiNoNameFilterFactory);
        tasks.put("oss-ai-no-name-filter-0.6", aiNoNameFilterFactory);

        tasks.put("oss-ai-reading-supplied-filter", aiReadingSuppliedFilterFactory);
        tasks.put("oss-ai-reading-supplied-filter-0.6", aiReadingSuppliedFilterFactory);

        tasks.put("oss-ai-training-data", aiTrainingDataFactory);
        tasks.put("oss-ai-training-data-0.6", aiTrainingDataFactory);

        tasks.put("oss-filter", filterFactory);
        tasks.put("oss-filter-0.6", filterFactory);

        tasks.put("oss-all-character-group-frequency-report", allFrequencyFactory);
        tasks.put("oss-all-character-group-frequency-report-0.6", allFrequencyFactory);

        tasks.put("oss-character-group-frequency-report", groupFrequencyFactory);
        tasks.put("oss-character-group-frequency-report-0.6", groupFrequencyFactory);

        return tasks;
    }
}
