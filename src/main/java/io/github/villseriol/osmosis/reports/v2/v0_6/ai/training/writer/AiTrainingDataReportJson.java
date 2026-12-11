// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportModel;
import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportRecord;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.IsReportWriter;
import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;


public class AiTrainingDataReportJson implements IsReportWriter {
    private final AiTrainingDataReportModel model;

    public AiTrainingDataReportJson(final AiTrainingDataReportModel model) {
        this.model = model;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void save(OutputStream out) throws IOException {
        JsonMapper mapper = JsonMapper.builder().disable(StreamWriteFeature.AUTO_CLOSE_TARGET)
                .enable(SerializationFeature.INDENT_OUTPUT).build();

        // Insertion-ordered so training is written before verification.
        Map<String, Object> sets = new LinkedHashMap<>();
        sets.put("training", blankMatchingPredictions(model.getTrainingRecords()));
        sets.put("verification", model.getVerificationRecords());

        mapper.writeValue(out, sets);
    }


    /**
     * Copies the records, blanking the prediction of every record whose
     * prediction already matches its reading, ignoring case, so that only the
     * predictions to be corrected are kept.
     *
     * @param records the records to copy
     * @return the copied records, in the same order
     */
    private static List<AiTrainingDataReportRecord> blankMatchingPredictions(
            final Set<AiTrainingDataReportRecord> records) {
        List<AiTrainingDataReportRecord> result = new ArrayList<>(records.size());

        for (AiTrainingDataReportRecord record : records) {
            if (isMatch(record.getReading(), record.getPrediction())) {
                result.add(new AiTrainingDataReportRecord(record.getId(), record.getType(), record.getDeterminant(),
                        record.getName(), record.getReading(), ""));
            } else {
                result.add(record);
            }
        }

        return result;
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
