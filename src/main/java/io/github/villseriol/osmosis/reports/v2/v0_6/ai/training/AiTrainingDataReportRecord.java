// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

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
}
