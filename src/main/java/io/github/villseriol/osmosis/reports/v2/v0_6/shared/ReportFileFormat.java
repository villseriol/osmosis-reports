// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.shared;

public enum ReportFileFormat {
    /**
     * TODO.
     */
    CSV("csv"),
    /**
     * TODO.
     */
    YAML("yaml"),
    /**
     * TODO.
     */
    JSON("json"),
    /**
     * TODO.
     */
    XLSX("xlsx");

    private final String format;

    ReportFileFormat(String format) {
        this.format = format;
    }


    public String getFormat() {
        return format;
    }


    public static ReportFileFormat fromFormat(String format) {
        for (ReportFileFormat value : values()) {
            if (value.format.equals(format)) {
                return value;
            }
        }

        throw new IllegalArgumentException("Unknown format: " + format);
    }
}
