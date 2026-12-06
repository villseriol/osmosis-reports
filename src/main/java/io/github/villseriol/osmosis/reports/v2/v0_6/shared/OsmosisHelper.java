// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.shared;

import java.util.Arrays;
import java.util.List;


public final class OsmosisHelper {

    private OsmosisHelper() {
    }


    public static BlacklistedTags parseBlacklistedTags(String value) {
        return new BlacklistedTags(splitTags(value));
    }


    public static WhitelistedTags parseWhitelistedTags(String value) {
        return new WhitelistedTags(splitTags(value));
    }


    private static List<String> splitTags(String value) {
        return Arrays.stream(value.split(",")).map(String::trim).filter(tag -> !tag.isEmpty()).toList();
    }
}
