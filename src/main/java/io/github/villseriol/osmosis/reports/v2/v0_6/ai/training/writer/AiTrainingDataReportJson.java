// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.writer;

import java.io.IOException;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.util.Map;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.AiTrainingDataReportModel;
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
        sets.put("training", model.getTrainingRecords());
        sets.put("verification", model.getVerificationRecords());

        mapper.writeValue(out, sets);
    }
}
