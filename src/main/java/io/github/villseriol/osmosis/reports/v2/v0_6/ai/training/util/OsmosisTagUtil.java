// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.ai.training.util;

import org.openstreetmap.osmosis.core.domain.v0_6.Entity;
import org.openstreetmap.osmosis.core.domain.v0_6.Tag;

import io.github.villseriol.osmosis.reports.v2.v0_6.shared.WhitelistedTags;


public final class OsmosisTagUtil {
    private OsmosisTagUtil() {
    }


    /**
     * Finds the entity's tag that comes first in the whitelist order. When two
     * tags share an order, the first in the entity's tag list wins.
     *
     * @param entity    the entity to search
     * @param whitelist the tags to look for, in priority order
     * @return the matching tag, or null if none is whitelisted
     */
    public static Tag findFirstMatch(Entity entity, WhitelistedTags whitelist) {
        Tag match = null;
        int matchOrder = Integer.MAX_VALUE;

        for (Tag tag : entity.getTags()) {
            int order = whitelist.getMatchOrder(tag.getKey());

            if (order >= 0 && order < matchOrder) {
                match = tag;
                matchOrder = order;
            }
        }

        return match;
    }


    /**
     * Returns whether the tag is present and has a value that is not blank.
     *
     * @param tag the tag, may be null
     * @return true if the tag has a non-blank value
     */
    public static boolean hasValue(Tag tag) {
        return tag != null && !tag.getValue().isBlank();
    }
}
