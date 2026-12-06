// This software is released into the Public Domain.  See copying.txt for details.
package io.github.villseriol.osmosis.reports.v2.v0_6.filter;

import org.openstreetmap.osmosis.core.domain.v0_6.Entity;


/**
 * Implemented by the compiled filter script: the script body receives the
 * entity as {@code entity} and returns whether it is passed on.
 */
public interface EntityPredicate {
    boolean test(Entity entity);
}
