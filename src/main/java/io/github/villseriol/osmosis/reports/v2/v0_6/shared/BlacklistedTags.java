// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;


public class BlacklistedTags {
    private final Set<String> tags;
    private final List<Pattern> patterns;

    public BlacklistedTags(Collection<String> tags) {
        this.tags = new HashSet<>();
        this.patterns = new ArrayList<>();
        for (String tag : tags) {
            if (tag.indexOf('*') >= 0) {
                this.patterns.add(wildcardToPattern(tag));
            } else {
                this.tags.add(tag);
            }
        }
    }


    public boolean isMatch(String key) {
        if (tags.contains(key)) {
            return true;
        }
        for (Pattern pattern : patterns) {
            if (pattern.matcher(key).matches()) {
                return true;
            }
        }
        return false;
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
