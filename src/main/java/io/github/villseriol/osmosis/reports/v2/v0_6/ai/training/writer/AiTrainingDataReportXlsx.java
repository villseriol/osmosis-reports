// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.IOException;
import java.io.OutputStream;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportModel;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportRecord;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;


public class AiTrainingDataReportXlsx implements IsReportWriter {
    // @formatter:off
    private static final String[] HEADER = {"id", "type", "determinant", "name", "reading", "prediction"};
    // @formatter:on

    // Column widths in characters, matching HEADER. Fixed rather than
    // auto-sized: the streaming workbook only holds a window of rows, so
    // auto-sizing would not see the whole sheet.

    // @formatter:off
    private static final int[] WIDTHS = {14, 10, 20, 30, 40, 40};
    // @formatter:on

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
            for (int i = 0; i < WIDTHS.length; i++) {
                sheet.setColumnWidth(i, WIDTHS[i] * 256);
            }

            // Pale yellow fill for rows where the prediction differs from the
            // reading, ignoring case.
            CellStyle mismatch = workbook.createCellStyle();
            mismatch.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            mismatch.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            int rowIndex = 0;

            Row header = sheet.createRow(rowIndex++);
            for (int i = 0; i < HEADER.length; i++) {
                header.createCell(i).setCellValue(HEADER[i]);
            }

            for (AiTrainingDataReportRecord record : model.getRecords()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(record.getId());
                row.createCell(1).setCellValue(record.getType());
                row.createCell(2).setCellValue(record.getDeterminant());
                row.createCell(3).setCellValue(record.getName());
                row.createCell(4).setCellValue(record.getReading());
                row.createCell(5).setCellValue(record.getPrediction());

                if (isMismatch(record.getReading(), record.getPrediction())) {
                    for (int i = 0; i < HEADER.length; i++) {
                        row.getCell(i).setCellStyle(mismatch);
                    }
                }
            }

            workbook.write(out);
        }
    }


    /**
     * Returns whether the prediction differs from the reading, ignoring case.
     * Two missing values are not a mismatch.
     *
     * @param reading the reading
     * @param prediction the prediction
     * @return true if they differ
     */
    private static boolean isMismatch(String reading, String prediction) {
        if (reading == null || prediction == null) {
            return reading != prediction;
        }

        return !reading.equalsIgnoreCase(prediction);
    }
}
