// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.openstreetmap.osmosis.core.OsmosisRuntimeException;

import io.github.villseriol.osmosis.romanize.v0_6.RomanizePipelineBuilder;
import io.github.villseriol.osmosis.romanize.v0_6.config.loader.XmlLoader;
import io.github.villseriol.osmosis.romanize.v0_6.config.model.NormalizeConfiguration;
import io.github.villseriol.osmosis.romanize.v0_6.unicode.Unimap;


public final class OsmosisRomanizeUtil {
    private OsmosisRomanizeUtil() {
    }


    /**
     * Builds a transliteration pipeline from a romanize configuration on the
     * classpath.
     *
     * <p>
     * Built without a pipeline context: a context-bound pipeline only runs for
     * tags listed in the configuration's tag vector, so a configuration without
     * one would change nothing. The romanize XmlLoader only reads files, so the
     * classpath resource is copied to a temporary file first.
     *
     * @param resource the classpath resource holding the configuration, e.g.
     *        {@code /oss-topojapan-romanize-config.xml}
     * @return the transliteration pipeline
     */
    public static Unimap createReadingPredictor(String resource) {
        try (InputStream in = OsmosisRomanizeUtil.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new OsmosisRuntimeException("Missing transliteration configuration " + resource);
            }

            Path config = Files.createTempFile("osmosis-romanize-config", ".xml");
            try {
                Files.copy(in, config, StandardCopyOption.REPLACE_EXISTING);

                NormalizeConfiguration configuration = XmlLoader.getInstance(NormalizeConfiguration.class)
                        .load(config.toFile());

                return new RomanizePipelineBuilder(configuration).build();
            } finally {
                Files.deleteIfExists(config);
            }
        } catch (IOException e) {
            throw new OsmosisRuntimeException("Failed to load transliteration configuration " + resource, e);
        }
    }
}
