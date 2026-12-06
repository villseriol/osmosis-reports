// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.writers;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;
import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;


public class AiNoNameReportJson implements IsReportWriter {
    private final Map<String, Map<String, Long>> occurrences;

    public AiNoNameReportJson(final Map<String, Map<String, Long>> occurrences) {
        this.occurrences = occurrences;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void save(OutputStream out) throws IOException {
        Map<String, KeyEntry> keys = new LinkedHashMap<>();

        for (Map.Entry<String, Map<String, Long>> key : new TreeMap<>(occurrences).entrySet()) {
            List<ValueEntry> values = new ArrayList<>();
            long total = 0;

            for (Map.Entry<String, Long> value : new TreeMap<>(key.getValue()).entrySet()) {
                values.add(new ValueEntry(value.getKey(), value.getValue()));
                total += value.getValue();
            }

            keys.put(key.getKey(), new KeyEntry(total, values));
        }

        JsonMapper mapper = JsonMapper.builder().disable(StreamWriteFeature.AUTO_CLOSE_TARGET)
                .enable(SerializationFeature.INDENT_OUTPUT).build();

        mapper.writeValue(out, keys);
    }

    private record KeyEntry(long occurrences, List<ValueEntry> values) {
    }

    private record ValueEntry(String value, long occurrences) {
    }
}
