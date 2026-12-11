// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Set;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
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
            // Pale yellow fill for rows where the prediction differs from the
            // reading, ignoring case.
            CellStyle mismatch = workbook.createCellStyle();
            mismatch.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            mismatch.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Bold font for the header row.
            Font bold = workbook.createFont();
            bold.setBold(true);
            CellStyle header = workbook.createCellStyle();
            header.setFont(bold);

            writeSheet(workbook.createSheet("training"), model.getTrainingRecords(), header, mismatch);
            writeSheet(workbook.createSheet("verification"), model.getVerificationRecords(), header, mismatch);

            workbook.write(out);
        }
    }


    /**
     * Writes a header row and one row per record to a sheet, highlighting
     * mismatched rows.
     *
     * @param sheet the sheet to write to
     * @param records the records to write
     * @param headerStyle the style for the header row
     * @param mismatch the style for rows whose prediction differs from the
     *        reading
     */
    private static void writeSheet(final Sheet sheet, final Set<AiTrainingDataReportRecord> records,
            final CellStyle headerStyle, final CellStyle mismatch) {
        for (int i = 0; i < WIDTHS.length; i++) {
            sheet.setColumnWidth(i, WIDTHS[i] * 256);
        }

        int rowIndex = 0;

        Row header = sheet.createRow(rowIndex++);
        for (int i = 0; i < HEADER.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(HEADER[i]);
            cell.setCellStyle(headerStyle);
        }

        for (AiTrainingDataReportRecord record : records) {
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
