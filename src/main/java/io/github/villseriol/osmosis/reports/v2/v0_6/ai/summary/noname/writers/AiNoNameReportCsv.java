// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.summary.noname.writers;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.io.output.CloseShieldOutputStream;

import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;


public class AiNoNameReportCsv implements IsReportWriter {
    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder().setHeader("key", "value", "occurrences")
            .setRecordSeparator("\n").build();

    private final Map<String, Map<String, Long>> occurrences;

    public AiNoNameReportCsv(final Map<String, Map<String, Long>> occurrences) {
        this.occurrences = occurrences;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void save(OutputStream out) throws IOException {
        Writer writer = new BufferedWriter(
                new OutputStreamWriter(CloseShieldOutputStream.wrap(out), StandardCharsets.UTF_8));

        try (CSVPrinter printer = new CSVPrinter(writer, FORMAT)) {
            for (Map.Entry<String, Map<String, Long>> key : new TreeMap<>(occurrences).entrySet()) {
                for (Map.Entry<String, Long> value : new TreeMap<>(key.getValue()).entrySet()) {
                    printer.printRecord(key.getKey(), value.getKey(), value.getValue());
                }
            }
        }
    }
}
