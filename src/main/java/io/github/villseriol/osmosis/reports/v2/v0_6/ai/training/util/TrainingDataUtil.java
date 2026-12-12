// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportRecord;


public final class TrainingDataUtil {
    /**
     * The input parameter format for training the sequence to sequence model.
     */
    public static final String INPUT_FORMAT = "type=%s | %s | text=%s | hint=%s";

    private TrainingDataUtil() {
    }


    /**
     * Converts a training record to the "input" text given to the model: its
     * type, determinant, name as the text, and prediction as the hint. The hint
     * is left blank when the prediction already matches the reading, ignoring
     * case.
     *
     * @param record the record to convert
     * @return the input text, in {@link #INPUT_FORMAT}
     */
    public static String toTrainingInputParameter(final AiTrainingDataReportRecord record) {
        String hint = record.getPrediction();
        if (isMatch(record.getReading(), record.getPrediction())) {
            hint = "";
        }

        return String.format(INPUT_FORMAT, record.getType(), record.getDeterminant(), record.getName(), hint);
    }


    /**
     * Converts a verification record to the "input" text given to the model:
     * its type, determinant, name as the text, and prediction as the hint. The
     * hint is always kept, as the model would be given it in use.
     *
     * @param record the record to convert
     * @return the input text, in {@link #INPUT_FORMAT}
     */
    public static String toVerificationInputParameter(final AiTrainingDataReportRecord record) {
        return String.format(INPUT_FORMAT, record.getType(), record.getDeterminant(), record.getName(),
                record.getPrediction());
    }


    /**
     * Converts a record to the "target" text the model should produce: its
     * reading.
     *
     * @param record the record to convert
     * @return the reading
     */
    public static String toOutputParameter(final AiTrainingDataReportRecord record) {
        return record.getReading();
    }


    /**
     * Returns whether the prediction matches the reading, ignoring case. A
     * missing value matches only another missing value.
     *
     * @param reading the reading
     * @param prediction the prediction
     * @return true if they match
     */
    private static boolean isMatch(final String reading, final String prediction) {
        if (reading == null || prediction == null) {
            return reading == prediction;
        }

        return reading.equalsIgnoreCase(prediction);
    }
}
