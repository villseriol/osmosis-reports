// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;


public class BlacklistedTags {
    // Both kept in the order they were given.
    private final List<String> tags;
    private final List<Pattern> patterns;

    public BlacklistedTags(Collection<String> tags) {
        this.tags = new ArrayList<>();
        this.patterns = new ArrayList<>();
        // Keep the first occurrence of each tag, dropping later duplicates.
        List<String> distinctTags = tags.stream().distinct().toList();

        for (String tag : distinctTags) {
            if (tag.indexOf('*') >= 0) {
                this.patterns.add(wildcardToPattern(tag));
            } else {
                this.tags.add(tag);
            }
        }
    }


    public boolean isMatch(String key) {
        return getMatchOrder(key) >= 0;
    }


    /**
     * Returns the order of the first tag or pattern that matches the key. Exact
     * tags always come before patterns: a tag's order is its position among the
     * tags, and a pattern's order is the number of tags plus its position among
     * the patterns. Lower is a higher priority.
     *
     * @param key the tag key
     * @return the order of the first match, or -1 if nothing matches
     */
    public int getMatchOrder(String key) {
        int index = tags.indexOf(key);
        if (index >= 0) {
            return index;
        }

        for (int i = 0; i < patterns.size(); i++) {
            if (patterns.get(i).matcher(key).matches()) {
                return tags.size() + i;
            }
        }

        return -1;
    }


    private static Pattern wildcardToPattern(String tag) {
        StringBuilder sb = new StringBuilder();
        String[] parts = tag.split("\\*", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(".*");
            }
            sb.append(Pattern.quote(parts[i]));
        }
        return Pattern.compile(sb.toString());
    }
}
