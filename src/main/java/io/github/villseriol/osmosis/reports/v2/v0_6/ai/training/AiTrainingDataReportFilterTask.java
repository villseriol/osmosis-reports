// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Bound;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;
import org.openstreetmap.osmosis.core.task.v0_6.SinkSource;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util.OsmosisTagUtil;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;


/**
 * Passes on only the entities the training data report can use: those with a
 * non-blank name, determinant and reading tag. Bounds are always passed on.
 */
public class AiTrainingDataReportFilterTask implements SinkSource {
    private static final Logger LOG = Logger.getLogger(AiTrainingDataReportFilterTask.class.getName());

    private final WhitelistedTags determinantTags;

    private final WhitelistedTags readingTags;

    private Sink sink;

    private long totalEntities;

    private long totalEntitiesPassed;

    public AiTrainingDataReportFilterTask(final WhitelistedTags determinantTags, final WhitelistedTags readingTags) {
        this.determinantTags = determinantTags;
        this.readingTags = readingTags;
    }


    /**
     * Returns whether the entity has a non-blank name tag, determinant tag and
     * reading tag.
     *
     * @param entity the entity to test
     * @return true if the entity is passed on
     */
    public boolean test(Entity entity) {
        return OsmosisTagUtil.hasValue(OsmosisTagUtil.findTag(entity, "name"))
                && OsmosisTagUtil.hasValue(OsmosisTagUtil.findFirstMatch(entity, determinantTags))
                && OsmosisTagUtil.hasValue(OsmosisTagUtil.findFirstMatch(entity, readingTags));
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

            if (test(entity)) {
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
        LOG.log(Level.INFO, "Total entities filtered: " + (totalEntities - totalEntitiesPassed));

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
