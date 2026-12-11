// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.util.LinkedHashSet;
import java.util.Set;


public class AiTrainingDataReportModel {
    // Each set is distinct by AiTrainingDataReportRecord.equals/hashCode, kept in
    // insertion order.
    private final Set<AiTrainingDataReportRecord> trainingRecords = new LinkedHashSet<>();

    private final Set<AiTrainingDataReportRecord> verificationRecords = new LinkedHashSet<>();

    /**
     * Adds a training record unless an equal one is already present.
     *
     * @param record the record to add
     * @return true if the record was added
     */
    public boolean addTrainingRecord(AiTrainingDataReportRecord record) {
        return trainingRecords.add(record);
    }


    /**
     * Adds a verification record unless an equal one is already present.
     *
     * @param record the record to add
     * @return true if the record was added
     */
    public boolean addVerificationRecord(AiTrainingDataReportRecord record) {
        return verificationRecords.add(record);
    }


    public Set<AiTrainingDataReportRecord> getTrainingRecords() {
        return trainingRecords;
    }


    public Set<AiTrainingDataReportRecord> getVerificationRecords() {
        return verificationRecords;
    }
}
