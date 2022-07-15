package org.weasis.manager.back.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;

public interface TargetService {

	List<TargetEntity> retrieveTargets();

	List<TargetEntity> retrieveTargetsByType(TargetType targetType);

	TargetEntity retrieveTargetByNameAndType(String targetName, TargetType targetType);

	TargetEntity retrieveTargetByName(String targetName);

	List<TargetEntity> retrieveTargetsByIds(List<Long> targetIds);

	List<TargetEntity> createTargets(List<TargetEntity> targets);

	boolean targetExistsByNameAndType(String targetName, TargetType targetType);

	boolean targetExistsByName(String targetName);

	boolean containsAGroup(List<TargetEntity> targets);

	ResponseEntity<Object> checkParametersAssociation(String groupName, List<TargetEntity> targets,
			TargetType targetType, Instant tStart, String messageType);

	ResponseEntity<Object> checkParametersDeleteTarget(String targetName, Instant tStart);

	void deleteTarget(TargetEntity target);

	Page<TargetEntity> retrieveTargets(boolean hasFilterInputBelongToMemberOf, Set<Long> idsFilterBelongToMemberOf,
			String targetName, TargetType targetType, Pageable pageable);

	int countTargetEntities(boolean hasFilterInputBelongToMemberOf, Set<Long> idsFilterBelongToMemberOf,
			String targetName, TargetType targetType);

	List<TargetEntity> retrieveTargetsContainingName(String name);

	int countTargetsContainingName(String name);

}
