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
}
