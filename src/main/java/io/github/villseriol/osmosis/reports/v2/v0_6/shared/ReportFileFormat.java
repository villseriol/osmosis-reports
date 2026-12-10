// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.shared;

public enum ReportFileFormat {
    /**
     * TODO.
     */
    CSV("csv", "csv"),
    /**
     * TODO.
     */
    YAML("yaml", "yaml"),
    /**
     * TODO.
     */
    JSON("json", "json"),
    /**
     * TODO.
     */
    XLSX("xlsx", "xlsx");

    private final String format;

    private final String extension;

    ReportFileFormat(String format, String extension) {
        this.format = format;
        this.extension = extension;
    }


    public String getFormat() {
        return format;
    }


    /**
     * Returns the file extension for this format, without the leading dot.
     *
     * @return the file extension
     */
    public String getExtension() {
        return extension;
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
