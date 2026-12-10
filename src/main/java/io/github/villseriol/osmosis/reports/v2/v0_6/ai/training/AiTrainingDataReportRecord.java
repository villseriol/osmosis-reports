// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.util.Objects;


public class AiTrainingDataReportRecord {
    private final long id;

    private final String type;

    private final String determinant;

    private final String name;

    private final String reading;

    private final String prediction;

    public AiTrainingDataReportRecord(final long id, final String type, final String determinant,
            final String name, final String reading, final String prediction) {
        this.id = id;
        this.type = type;
        this.determinant = determinant;
        this.name = name;
        this.reading = reading;
        this.prediction = prediction;
    }


    public long getId() {
        return id;
    }


    public String getType() {
        return type;
    }


    public String getDeterminant() {
        return determinant;
    }


    public String getName() {
        return name;
    }


    public String getReading() {
        return reading;
    }


    public String getPrediction() {
        return prediction;
    }


    /**
     * Records are equal when their determinant and name are equal; the other
     * fields are ignored.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof AiTrainingDataReportRecord other)) {
            return false;
        }

        return Objects.equals(determinant, other.determinant) && Objects.equals(name, other.name);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(determinant, name);
    }
}
