// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.filter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.codehaus.commons.compiler.CompileException;
import org.codehaus.janino.ScriptEvaluator;
import org.openstreetmap.osmosis.core.OsmosisRuntimeException;
import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Bound;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;
import org.openstreetmap.osmosis.core.task.v0_6.SinkSource;


public class FilterTask implements SinkSource {
    private static final Logger LOG = Logger.getLogger(FilterTask.class.getName());

    private static final String[] PARAMETER_NAMES = {"entity"};

    private final EntityPredicate predicate;

    private Sink sink;

    private long totalEntities;

    private long totalEntitiesPassed;

    public FilterTask(final Path scriptPath) {
        this.predicate = compile(readFile(scriptPath), scriptPath.toString());
    }


    private FilterTask(final EntityPredicate predicate) {
        this.predicate = predicate;
    }


    /**
     * Creates a filter from a script bundled with the plugin.
     *
     * @param resource the classpath resource holding the script, e.g. {@code /filters/ai-no-name.janino}
     * @return the filter task
     */
    public static FilterTask fromResource(String resource) {
        return new FilterTask(compile(readResource(resource), resource));
    }


    private static String readFile(Path scriptPath) {
        try {
            return Files.readString(scriptPath);
        } catch (IOException e) {
            throw new OsmosisRuntimeException("Failed to read filter script " + scriptPath, e);
        }
    }


    private static String readResource(String resource) {
        try (InputStream in = FilterTask.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new OsmosisRuntimeException("Filter script resource not found: " + resource);
            }

            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new OsmosisRuntimeException("Failed to read filter script resource " + resource, e);
        }
    }


    private static EntityPredicate compile(String script, String scriptName) {
        ScriptEvaluator evaluator = new ScriptEvaluator();
        // The plugin's classes, osmosis included, are only visible through the
        // plugin class loader, so the script is compiled against it.
        evaluator.setParentClassLoader(FilterTask.class.getClassLoader());
        evaluator.setDefaultImports("org.openstreetmap.osmosis.core.domain.v0_6.*");

        try {
            return evaluator.createFastEvaluator(script, EntityPredicate.class, PARAMETER_NAMES);
        } catch (CompileException e) {
            throw new OsmosisRuntimeException("Failed to compile filter script " + scriptName, e);
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void setSink(Sink sink) {
        this.sink = sink;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void initialize(Map<String, Object> metaData) {
        LOG.log(Level.FINE, "initialize");

        sink.initialize(metaData);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void process(EntityContainer entityContainer) {
        Entity entity = entityContainer.getEntity();

        if (entity instanceof Bound) {
            sink.process(entityContainer);
        } else {
            totalEntities++;

            if (predicate.test(entity)) {
                totalEntitiesPassed++;
                sink.process(entityContainer);
            }
        }
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void complete() {
        LOG.log(Level.FINE, "complete");
        LOG.log(Level.INFO, "Total entities: " + totalEntities);
        LOG.log(Level.INFO, "Total entities passed: " + totalEntitiesPassed);

        sink.complete();
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void close() {
        LOG.log(Level.FINE, "close");

        sink.close();
    }
}
