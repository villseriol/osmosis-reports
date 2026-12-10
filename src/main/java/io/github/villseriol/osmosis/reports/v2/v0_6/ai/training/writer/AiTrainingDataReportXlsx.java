// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.IOException;
import java.io.OutputStream;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportModel;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportRecord;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;


public class AiTrainingDataReportXlsx implements IsReportWriter {
    private static final String[] HEADER = { "determinant", "name", "reading", "prediction" };

    private final AiTrainingDataReportModel model;

    public AiTrainingDataReportXlsx(final AiTrainingDataReportModel model) {
        this.model = model;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void save(OutputStream out) throws IOException {
        // Streaming workbook: keeps only a window of rows in memory.
        try (SXSSFWorkbook workbook = new SXSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("training-data");
            int rowIndex = 0;

            Row header = sheet.createRow(rowIndex++);
            for (int i = 0; i < HEADER.length; i++) {
                header.createCell(i).setCellValue(HEADER[i]);
            }

            for (AiTrainingDataReportRecord record : model.getRecords()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(record.getDeterminant());
                row.createCell(1).setCellValue(record.getName());
                row.createCell(2).setCellValue(record.getReading());
                row.createCell(3).setCellValue(record.getPrediction());
            }

            workbook.write(out);
        }
    }
}
