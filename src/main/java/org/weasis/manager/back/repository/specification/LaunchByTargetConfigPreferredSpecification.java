package org.weasis.manager.back.repository.specification;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.validation.Valid;
import org.springframework.data.jpa.domain.Specification;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;

/**
 * Specification for the launch repository
 */
public class LaunchByTargetConfigPreferredSpecification implements Specification<LaunchEntity> {

	@Serial
	private static final long serialVersionUID = -4108425249170166771L;

	private static final String LAUNCH_ENTITY_PK = "launchEntityPK";

	@Valid
	private final List<TargetEntity> targets;

	@Valid
	private final List<LaunchConfigEntity> configs;

	@Valid
	private final List<LaunchPreferredEntity> preferred;

	/**
	 * Constructor with parameters
	 * @param targets Target Entities
	 * @param configs Config Entities
	 * @param preferred Preferred Entities
	 */
	public LaunchByTargetConfigPreferredSpecification(List<TargetEntity> targets, List<LaunchConfigEntity> configs,
			List<LaunchPreferredEntity> preferred) {
		this.targets = targets;
		this.configs = configs;
		this.preferred = preferred;
	}

	@Override
	public Predicate toPredicate(Root<LaunchEntity> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
		// Predicates to fill
		List<Predicate> predicates = new ArrayList<>();

		// Paths
		Path<Long> pTargetId = root.get(LAUNCH_ENTITY_PK).get("targetId");
		Path<Long> pConfigId = root.get(LAUNCH_ENTITY_PK).get("launchConfigId");
		Path<Long> pPreferredId = root.get(LAUNCH_ENTITY_PK).get("launchPreferredId");

		// Target
		if (targets != null && !targets.isEmpty()) {
			predicates.add(pTargetId
				.in(targets.stream().filter(Objects::nonNull).map(TargetEntity::getId).collect(Collectors.toList())));
		}

		// Config
		if (configs != null && !configs.isEmpty()) {
			predicates.add(pConfigId.in(configs.stream()
				.filter(Objects::nonNull)
				.map(LaunchConfigEntity::getId)
				.collect(Collectors.toList())));
		}

		// Preferred
		if (preferred != null && !preferred.isEmpty()) {
			predicates.add(pPreferredId.in(preferred.stream()
				.filter(Objects::nonNull)
				.map(LaunchPreferredEntity::getId)
				.collect(Collectors.toList())));
		}

		return cb.and(predicates.toArray(new Predicate[] {}));
	}

}
