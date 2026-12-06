// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.noname;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Bound;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;
import org.openstreetmap.osmosis.core.task.v0_6.SinkSource;


public class AiNoNameFinderTask implements SinkSource {
    private static final Logger LOG = Logger.getLogger(AiNoNameFinderTask.class.getName());

    private static final List<String> NAME_TAGS_WITH_READINGS = List.of("name:en", "name:ja_rm", "name:ja-Latn",
            "name:ja-Hira", "int_name", "brand:en");

    private static final List<String> NAME_TAGS = List.of("brand", "name");

    private Sink sink;

    public AiNoNameFinderTask() {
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
        } else if (hasNameWithoutReading(entity)) {
            sink.process(entityContainer);
        }
    }


    private static boolean hasNameWithoutReading(Entity entity) {
        boolean hasName = false;

        for (Tag tag : entity.getTags()) {
            if (NAME_TAGS_WITH_READINGS.contains(tag.getKey())) {
                return false;
            }

            if (NAME_TAGS.contains(tag.getKey())) {
                hasName = true;
            }
        }

        return hasName;
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void complete() {
        LOG.log(Level.FINE, "complete");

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
