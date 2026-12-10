// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.shared;

import java.util.Collection;


public class WhitelistedTags {
    private final BlacklistedTags tags;

    public WhitelistedTags(Collection<String> tags) {
        this.tags = new BlacklistedTags(tags);
    }


    /**
     * Inverse of {@link BlacklistedTags#isMatch(String)}: matches any key that
     * is not in the whitelist.
     *
     * @param key the tag key
     * @return true if the key is not whitelisted
     */
    public boolean isMatch(String key) {
        return !tags.isMatch(key);
    }


    /**
     * Returns the position, in the order the whitelist was given, of the first
     * tag or pattern that matches the key. Lower is a higher priority.
     *
     * <p>
     * Not inverted like {@link #isMatch(String)}: a whitelisted key gets its
     * position, and a key that is not whitelisted gets -1.
     *
     * @param key the tag key
     * @return the position of the first match, or -1 if the key is not
     *         whitelisted
     */
    public int getMatchOrder(String key) {
        return tags.getMatchOrder(key);
    }
}
