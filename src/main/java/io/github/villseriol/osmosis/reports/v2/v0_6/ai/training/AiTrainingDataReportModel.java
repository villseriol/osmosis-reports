// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.util.LinkedHashSet;
import java.util.Set;


public class AiTrainingDataReportModel {
    // Distinct by AiTrainingDataReportRecord.equals/hashCode, kept in insertion
    // order.
    private final Set<AiTrainingDataReportRecord> records = new LinkedHashSet<>();

    /**
     * Adds a record unless an equal one is already present.
     *
     * @param record the record to add
     * @return true if the record was added
     */
    public boolean addRecord(AiTrainingDataReportRecord record) {
        return records.add(record);
    }


    public Set<AiTrainingDataReportRecord> getRecords() {
        return records;
    }
}
