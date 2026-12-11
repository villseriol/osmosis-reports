// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.openstreetmap.osmosis.core.container.v0_6.EntityContainer;
import org.openstreetmap.osmosis.core.domain.v0_6.Bound;
import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;
import org.openstreetmap.osmosis.core.task.v0_6.Sink;
import org.openstreetmap.osmosis.core.task.v0_6.SinkSource;

import io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util.OsmosisTagUtil;
import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;


/**
 * Passes on only the entities the training data report can use: those with a
 * non-blank name, determinant and reading tag, whose name is not written
 * entirely in Basic Latin and Latin-1 Supplement characters. Bounds are
 * dropped.
 */
public class AiTrainingDataReportFilterTask implements SinkSource {
    private static final Logger LOG = Logger.getLogger(AiTrainingDataReportFilterTask.class.getName());

    // Basic Latin block, U+0000 to U+007F.
    private static final int BASIC_LATIN_START = 0x0000;

    private static final int BASIC_LATIN_END = 0x007F;

    // Latin-1 Supplement block, U+0080 to U+00FF.
    private static final int LATIN_1_SUPPLEMENT_START = 0x0080;

    private static final int LATIN_1_SUPPLEMENT_END = 0x00FF;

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
     * reading tag, and a name that is not written entirely in Basic Latin and
     * Latin-1 Supplement characters.
     *
     * @param entity the entity to test
     * @return true if the entity is passed on
     */
    public boolean test(Entity entity) {
        Tag name = OsmosisTagUtil.findTag(entity, "name");

        return OsmosisTagUtil.hasValue(name) && !isLatinOnly(name.getValue())
                && OsmosisTagUtil.hasValue(OsmosisTagUtil.findFirstMatch(entity, determinantTags))
                && OsmosisTagUtil.hasValue(OsmosisTagUtil.findFirstMatch(entity, readingTags));
    }


    /**
     * Returns whether every character of the value is in the Basic Latin or
     * Latin-1 Supplement block, U+0000 to U+00FF.
     *
     * @param value the value to test
     * @return true if the value holds no character outside those blocks
     */
    private static boolean isLatinOnly(final String value) {
        return value.codePoints().allMatch(AiTrainingDataReportFilterTask::isLatin);
    }


    /**
     * Returns whether the code point is in the Basic Latin or Latin-1
     * Supplement block.
     *
     * @param codePoint the code point to test
     * @return true if the code point is in either block
     */
    private static boolean isLatin(final int codePoint) {
        return (codePoint >= BASIC_LATIN_START && codePoint <= BASIC_LATIN_END)
                || (codePoint >= LATIN_1_SUPPLEMENT_START && codePoint <= LATIN_1_SUPPLEMENT_END);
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
            return;
        }

        totalEntities++;

        if (test(entity)) {
            totalEntitiesPassed++;
            sink.process(entityContainer);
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
