package org.weasis.manager.back.entity.comparator;

import java.io.Serial;
import java.io.Serializable;
import java.util.Comparator;
import org.weasis.manager.back.entity.TargetEntity;

/**
 * Comparator used to order target by targets types Order define in the enum
 * TargetType
 */
public class TargetOrderComparator implements Comparator<TargetEntity>, Serializable {

	@Serial
	private static final long serialVersionUID = 5417218534731647908L;

	@Override
	public int compare(TargetEntity t1, TargetEntity t2) {
		return Integer.compare(t1.getType().getOrder(), t2.getType().getOrder());
	}

}
