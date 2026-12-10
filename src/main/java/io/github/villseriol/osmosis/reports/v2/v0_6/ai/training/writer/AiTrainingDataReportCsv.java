// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.io.output.CloseShieldOutputStream;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportModel;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportRecord;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;


public class AiTrainingDataReportCsv implements IsReportWriter {
    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader("id", "type", "determinant", "name", "reading", "prediction").setRecordSeparator("\n").build();

    private final AiTrainingDataReportModel model;

    public AiTrainingDataReportCsv(final AiTrainingDataReportModel model) {
        this.model = model;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void save(OutputStream out) throws IOException {
        Writer writer = new BufferedWriter(
                new OutputStreamWriter(CloseShieldOutputStream.wrap(out), StandardCharsets.UTF_8));

        try (CSVPrinter printer = new CSVPrinter(writer, FORMAT)) {
            for (AiTrainingDataReportRecord record : model.getRecords()) {
                printer.printRecord(record.getId(), record.getType(), record.getDeterminant(), record.getName(),
                        record.getReading(), record.getPrediction());
            }
        }
    }
}
