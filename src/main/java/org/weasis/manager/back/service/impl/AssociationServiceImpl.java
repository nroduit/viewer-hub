package org.weasis.manager.back.service.impl;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.AssociationModel;
import org.weasis.manager.back.model.AssociationModelFilter;
import org.weasis.manager.back.service.AssociationService;
import org.weasis.manager.back.service.GroupService;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.service.TargetService;

/**
 * Association service
 */
@Service
public class AssociationServiceImpl implements AssociationService {

	// Services
	private final TargetService targetService;

	private final GroupService groupService;

	private final LaunchPreferenceService launchService;

	/**
	 * Constructor
	 * @param targetService target service
	 * @param groupService group service
	 * @param launchService launch service
	 */
	@Autowired
	public AssociationServiceImpl(final TargetService targetService, final GroupService groupService,
			final LaunchPreferenceService launchService) {
		this.targetService = targetService;
		this.groupService = groupService;
		this.launchService = launchService;
	}

	/**
	 * Retrieve the association models depending on the filters
	 * @param associationModelFilter Filter
	 * @param pageable Pageable
	 * @return association models found
	 */
	@Override
	public Page<AssociationModel> retrieveAssociationModels(AssociationModelFilter associationModelFilter,
			Pageable pageable) {
		return targetService
				.retrieveTargets(hasFilterInputBelongToMemberOf(associationModelFilter),
						retrieveIdsFilterBelongToMemberOf(associationModelFilter),
						associationModelFilter.getTargetName(), associationModelFilter.getTargetType(), pageable)
				.map(targetEntity -> {
					AssociationModel associationModel = new AssociationModel();
					associationModel.setTarget(targetEntity);
					associationModel.setBelongToMemberOf(retrieveBelongToMemberOf(targetEntity));
					return associationModel;
				});
	}

	/**
	 * Retrieve the ids of the targets to look for if the filter BelongToMemberOf has an
	 * input
	 * @param associationModelFilter Filter
	 * @return Ids found
	 */
	private Set<Long> retrieveIdsFilterBelongToMemberOf(AssociationModelFilter associationModelFilter) {
		Set<Long> idsFilterBelongToMemberOf = new HashSet<>();

		// Case input in the filter of the column BelongToMemberOf
		if (hasFilterInputBelongToMemberOf(associationModelFilter)
				// Limit to 100 matches in order to not slow down the application
				&& hasNotTooMuchTargetsContainingNameBelongToMemberOfFilter(
						associationModelFilter.getBelongToMemberOf())) {

			// Find targets containing the input in the filter of the column
			// BelongToMemberOf
			List<TargetEntity> targetsContainingNameBelongToMemberOf = targetService
					.retrieveTargetsContainingName(associationModelFilter.getBelongToMemberOf());

			// Retrieve the ids of targets corresponding to the input
			if (targetsContainingNameBelongToMemberOf != null) {
				// Find groups
				targetsContainingNameBelongToMemberOf.forEach(targetEntity -> {
					idsFilterBelongToMemberOf.addAll(groupService.retrieveGroupsByGroup(targetEntity).stream()
							.map(g -> g.getGroupEntityPK().getMemberId()).collect(Collectors.toSet()));
					idsFilterBelongToMemberOf.addAll(groupService.retrieveGroupsByMember(targetEntity).stream()
							.map(g -> g.getGroupEntityPK().getGroupId()).collect(Collectors.toSet()));
				});
			}
		}
		return idsFilterBelongToMemberOf;
	}

	/**
	 * Input in the filter of the column BelongToMember has been set. Start the search
	 * filter on this column only if input has more than 2 characters
	 * @param associationModelFilter Filter
	 * @return true if the search filter should be activated
	 */
	@Override
	public boolean hasFilterInputBelongToMemberOf(AssociationModelFilter associationModelFilter) {
		return associationModelFilter.getBelongToMemberOf() != null
				&& !associationModelFilter.getBelongToMemberOf().trim().isEmpty()
				&& associationModelFilter.getBelongToMemberOf().trim().length() > 2;
	}

	/**
	 * Count the number of association models corresponding to the filters
	 * @param associationModelFilter Filter
	 * @return count number
	 */
	@Override
	public int countAssociationModels(AssociationModelFilter associationModelFilter) {
		return targetService.countTargetEntities(hasFilterInputBelongToMemberOf(associationModelFilter),
				retrieveIdsFilterBelongToMemberOf(associationModelFilter), associationModelFilter.getTargetName(),
				associationModelFilter.getTargetType());
	}

	/**
	 * Case user or host: retrieve groups for which the target belongs to Case group
	 * (usergroup or hostgroup): retrieve members of the target group
	 * @param targetEntity Target to evaluate
	 * @return List of targets found
	 */
	private List<TargetEntity> retrieveBelongToMemberOf(TargetEntity targetEntity) {
		return Objects.equals(targetEntity.getType(), TargetType.HOST)
				|| Objects.equals(targetEntity.getType(), TargetType.USER) ? retrieveGroupsBelongsTo(targetEntity)
						: retrieveTargetsMemberOf(targetEntity);
	}

	/**
	 * Retrieve targets member of the group in parameter
	 * @param targetEntity Group to evaluate
	 * @return List of targets member of the group
	 */
	private List<TargetEntity> retrieveTargetsMemberOf(TargetEntity targetEntity) {
		return targetService.retrieveTargetsByIds(groupService.retrieveGroupsByGroup(targetEntity).stream()
				.map(g -> g.getGroupEntityPK().getMemberId()).collect(Collectors.toList()));
	}

	/**
	 * Retrieve groups for which the target in parameter belongs to
	 * @param targetEntity Target to evaluate
	 * @return List of groups for which the target belong to
	 */
	@Override
	public List<TargetEntity> retrieveGroupsBelongsTo(TargetEntity targetEntity) {
		return targetService.retrieveTargetsByIds(groupService.retrieveGroupsByMember(targetEntity).stream()
				.map(g -> g.getGroupEntityPK().getGroupId()).collect(Collectors.toList()));
	}

	/**
	 * Update values in backend for BelongToMemberOf column
	 * @param target Target of the row selected
	 * @param modifiedBelongToMemberOf Modified list of BelongToMemberOf in UI before call
	 * of backend
	 */
	@Override
	public void updateBelongToMemberOf(TargetEntity target, List<TargetEntity> modifiedBelongToMemberOf) {
		List<TargetEntity> originalBelongToMemberOf = retrieveBelongToMemberOf(target);

		if (originalBelongToMemberOf.size() > modifiedBelongToMemberOf.size()) {
			// case remove target: find the target to delete
			TargetEntity targetToRemoveAssociation = originalBelongToMemberOf.stream()
					.filter(t -> !modifiedBelongToMemberOf.contains(t)).findFirst().orElse(null);
			if (targetToRemoveAssociation != null) {
				if (Objects.equals(targetToRemoveAssociation.getType(), TargetType.HOST)
						|| Objects.equals(targetToRemoveAssociation.getType(), TargetType.USER)) {
					groupService.deleteMembers(target, Collections.singletonList(targetToRemoveAssociation));
				}
				else {
					groupService.deleteGroups(target, Collections.singletonList(targetToRemoveAssociation));
				}
			}
		}
		else {
			// case add target: find the target to add
			TargetEntity targetToAddAssociation = modifiedBelongToMemberOf.stream()
					.filter(t -> !originalBelongToMemberOf.contains(t)).findFirst().orElse(null);
			if (targetToAddAssociation != null) {
				if (Objects.equals(targetToAddAssociation.getType(), TargetType.HOST)
						|| Objects.equals(targetToAddAssociation.getType(), TargetType.USER)) {
					groupService.createGroupAssociation(target, Collections.singletonList(targetToAddAssociation));
				}
				else {
					groupService.createGroupAssociation(targetToAddAssociation, Collections.singletonList(target));
				}
			}
		}
	}

	/**
	 * Retrieve all targets
	 * @return all targets
	 */
	@Override
	public List<TargetEntity> retrieveTargets() {
		return targetService.retrieveTargets();
	}

	/**
	 * Limit to 100 matches in order to not slow down the application
	 * @param name Name to evaluate
	 * @return true if not too much
	 */
	@Override
	public boolean hasNotTooMuchTargetsContainingNameBelongToMemberOfFilter(String name) {
		return targetService.countTargetsContainingName(name) < 100;
	}

	/**
	 * Create a target entity if name not already existing
	 * @param targetToCreate Target to create
	 * @return true if it has been created
	 */
	@Override
	public boolean createTarget(TargetEntity targetToCreate) {
		return !targetService.targetExistsByName(targetToCreate.getName())
				&& !targetService.createTargets(Collections.singletonList(targetToCreate)).isEmpty();
	}

	/**
	 * Retrieve the launch models corresponding to the target id in parameter
	 * @param targetEntity Target
	 * @return launch models found
	 */
	@Override
	public List<LaunchEntity> retrieveLaunches(TargetEntity targetEntity) {
		// Retrieve launches/launch config/launch prefered corresponding to the target
		List<LaunchEntity> launches = launchService.retrieveLaunchesById(targetEntity);
		List<LaunchConfigEntity> launchConfigEntities = launchService.retrieveLaunchConfigsById(
				launches.stream().map(l -> l.getLaunchEntityPK().getLaunchConfigId()).collect(Collectors.toList()));
		List<LaunchPreferredEntity> launchPreferedEntities = launchService.retrieveLaunchPreferedById(
				launches.stream().map(l -> l.getLaunchEntityPK().getLaunchPreferredId()).collect(Collectors.toList()));

		// Fill the associated entities
		launchService.fillAssociatedEntitiesLaunches(Collections.singletonList(targetEntity), launchPreferedEntities,
				launchConfigEntities, launches);

		return launches;
	}

}
