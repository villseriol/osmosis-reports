// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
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
import io.github.villseriol.osmosis.romanize.v0_6.unicode.UnicodeRange;


/**
 * Passes on only the entities the training data report can use: those with a
 * non-blank name, determinant and reading tag, whose name is not written
 * entirely in Basic Latin and Latin-1 Supplement characters, and whose reading
 * has at least as many Japanese characters as the name. Bounds are dropped.
 */
public class AiTrainingDataReportFilterTask implements SinkSource {
    private static final Logger LOG = Logger.getLogger(AiTrainingDataReportFilterTask.class.getName());

    // Unicode blocks whose characters count as Latin.
    private static final Set<UnicodeRange> LATIN_RANGES = EnumSet.of(UnicodeRange.BASIC_LATIN,
            UnicodeRange.LATIN_1_SUPPLEMENT);

    // Unicode blocks whose characters count as Japanese.
    private static final Set<UnicodeRange> JAPANESE_RANGES = EnumSet.of(UnicodeRange.CJK_SYMBOLS_AND_PUNCTUATION,
            UnicodeRange.HIRAGANA, UnicodeRange.KATAKANA, UnicodeRange.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A,
            UnicodeRange.CJK_UNIFIED_IDEOGRAPHS, UnicodeRange.CJK_RADICALS_SUPPLEMENT, UnicodeRange.KANGXI_RADICALS,
            UnicodeRange.CJK_COMPATIBILITY_IDEOGRAPHS, UnicodeRange.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B,
            UnicodeRange.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_C, UnicodeRange.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_D);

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
     * reading tag, a name that is not written entirely in Basic Latin and
     * Latin-1 Supplement characters, and a reading with at least as many
     * Japanese characters as the name.
     *
     * @param entity the entity to test
     * @return true if the entity is passed on
     */
    public boolean test(Entity entity) {
        Tag name = OsmosisTagUtil.findTag(entity, "name");
        Tag reading = OsmosisTagUtil.findFirstMatch(entity, readingTags);

        return OsmosisTagUtil.hasValue(name) && !isLatinOnly(name.getValue())
                && OsmosisTagUtil.hasValue(OsmosisTagUtil.findFirstMatch(entity, determinantTags))
                && OsmosisTagUtil.hasValue(reading)
                && countJapanese(reading.getValue()) >= countJapanese(name.getValue());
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
        return isInRanges(codePoint, LATIN_RANGES);
    }


    /**
     * Counts the Japanese characters in the value: those in any of the
     * {@link #JAPANESE_RANGES} blocks.
     *
     * @param value the value to count
     * @return the number of Japanese code points
     */
    private static long countJapanese(final String value) {
        return value.codePoints().filter(AiTrainingDataReportFilterTask::isJapanese).count();
    }


    /**
     * Returns whether the code point is in one of the {@link #JAPANESE_RANGES}
     * blocks.
     *
     * @param codePoint the code point to test
     * @return true if the code point is Japanese
     */
    private static boolean isJapanese(final int codePoint) {
        return isInRanges(codePoint, JAPANESE_RANGES);
    }


    /**
     * Returns whether the code point is in any of the given blocks.
     *
     * @param codePoint the code point to test
     * @param ranges the blocks to test against
     * @return true if one of the blocks contains the code point
     */
    private static boolean isInRanges(final int codePoint, final Set<UnicodeRange> ranges) {
        for (UnicodeRange range : ranges) {
            if (range.contains(codePoint)) {
                return true;
            }
        }

        return false;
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
