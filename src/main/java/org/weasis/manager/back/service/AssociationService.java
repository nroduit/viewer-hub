package org.weasis.manager.back.service;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.model.AssociationModel;
import org.weasis.manager.back.model.AssociationModelFilter;

public interface AssociationService {

	Page<AssociationModel> retrieveAssociationModels(AssociationModelFilter associationModelFilter, Pageable pageable);

	boolean hasFilterInputBelongToMemberOf(AssociationModelFilter associationModelFilter);

	int countAssociationModels(AssociationModelFilter associationModelFilter);

	List<TargetEntity> retrieveGroupsBelongsTo(TargetEntity targetEntity);

	void updateBelongToMemberOf(TargetEntity target, List<TargetEntity> modifiedBelongToMemberOf);

	List<TargetEntity> retrieveTargets();

	boolean hasNotTooMuchTargetsContainingNameBelongToMemberOfFilter(String name);

	boolean createTarget(TargetEntity targetToCreate);

	List<LaunchEntity> retrieveLaunches(TargetEntity targetEntity);

}
