package org.weasis.manager.back.entity.comparator;

import java.util.Comparator;
import org.weasis.manager.back.entity.LaunchEntity;


/**
 * Comparator used to order launch entities by targets types
 * Order define in the enum TargetType
 */
public class LaunchByTargetOrderComparator implements Comparator<LaunchEntity> {
    @Override public int compare(LaunchEntity l1, LaunchEntity l2) {
        return Integer
                .compare(l1.getAssociatedTarget().getType().getOrder(), l2.getAssociatedTarget().getType().getOrder());
    }
}
