package org.weasis.manager.back.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.ErrorMessage;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.service.TargetService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * Service managing the targets
 */
@Service
@Transactional
public class TargetServiceImpl implements TargetService {

	private static final Logger LOGGER = LoggerFactory.getLogger(TargetServiceImpl.class);

	// Repositories
	private final TargetRepository targetRepository;

	@Autowired
	public TargetServiceImpl(TargetRepository targetRepository) {
		this.targetRepository = targetRepository;
	}

	/**
	 * Retrieve all the targets
	 * @return all targets
	 */
	@Override
	public List<TargetEntity> retrieveTargets() {
		return targetRepository.findAll();
	}

	/**
	 * Returns the list of targets by the type in parameter
	 * @param targetType TargetType
	 * @return the list of targets by the type in parameter
	 */
	@Override
	public List<TargetEntity> retrieveTargetsByType(TargetType targetType) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("TargetService -> retrieveTargetsByType");

		// Retrieve the different targets from DB
		List<TargetEntity> results = targetRepository.findByType(targetType);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return results;
	}

	/**
	 * Returns the targets by the name and type in parameter
	 * @param targetName Target Name
	 * @param targetType TargetType
	 * @return target by the name and type in parameter
	 */
	@Override
	public TargetEntity retrieveTargetByNameAndType(String targetName, TargetType targetType) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("TargetService -> retrieveTargetByNameAndType");

		// Retrieve the DB
		TargetEntity target = targetRepository.findByNameIgnoreCaseAndType(targetName, targetType);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return target;
	}

	/**
	 * Returns the targets by the name in parameter
	 * @param targetName Target Name
	 * @return target by the name in parameter
	 */
	@Override
	public TargetEntity retrieveTargetByName(String targetName) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("TargetService -> retrieveTargetByName");

		// Retrieve the target
		TargetEntity target = targetRepository.findByNameIgnoreCase(targetName);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return target;
	}

	/**
	 * Retrieve targets by their ids
	 * @param targetIds Target ids
	 * @return Targets found
	 */
	@Override
	public List<TargetEntity> retrieveTargetsByIds(List<Long> targetIds) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("TargetService -> retrieveTargetsByIds");

		// Retrieve the target
		List<TargetEntity> targets = targetRepository.findAllById(targetIds);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return targets;
	}

	/**
	 * Save the targets provided and return the created targets
	 * @param targets Targets to create
	 * @return Created targets
	 */
	@Override
	public List<TargetEntity> createTargets(List<TargetEntity> targets) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("TargetService -> createTargets");

		// Save the targets provided
		List<TargetEntity> targetEntities = targetRepository.saveAll(targets);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return targetEntities;
	}

	/**
	 * Check if the target exist by the name and type provided in parameter
	 * @param targetName Name of the target
	 * @param targetType Target type
	 * @return true if the target with the name and type in parameter exists
	 */
	@Override
	public boolean targetExistsByNameAndType(String targetName, TargetType targetType) {
		return targetRepository.existsByNameIgnoreCaseAndType(targetName, targetType);
	}

	/**
	 * Check if the target exist by the name provided in parameter
	 * @param targetName Name of the target
	 * @return true if the target with the name in parameter exists
	 */
	@Override
	public boolean targetExistsByName(String targetName) {
		return targetRepository.existsByNameIgnoreCase(targetName);
	}

	/**
	 * Check if the list of target names in parameter contains a group
	 * @param targets List of target names
	 * @return true if there is at least one group in the list of target names
	 */
	@Override
	public boolean containsAGroup(List<TargetEntity> targets) {
		return targets.stream().anyMatch(t -> Objects.equals(TargetType.HOST_GROUP,
				targetRepository.findByNameIgnoreCase(t.getName()).getType())
				|| Objects.equals(TargetType.USER_GROUP, targetRepository.findByNameIgnoreCase(t.getName()).getType()));
	}

	/**
	 * Check potential errors in the input of the request
	 * @param groupName Group name
	 * @param targets Targets to associate
	 * @param targetType Target type
	 * @param tStart Logger time
	 * @return if errors return response error message, null otherwise
	 */
	@Override
	public ResponseEntity<Object> checkParametersAssociation(String groupName, List<TargetEntity> targets,
			TargetType targetType, Instant tStart, String messageType) {
		ResponseEntity<Object> response = null;
		// Determine the target type of the group
		TargetType groupType = Objects.equals(TargetType.HOST, targetType) ? TargetType.HOST_GROUP
				: TargetType.USER_GROUP;

		if (groupName == null || groupName.trim().isEmpty() || targets.isEmpty()
				|| targets.stream().anyMatch(t -> t.getName() == null)) {
			// case there is an error in the name of the group name / group name is empty
			// / empty target list / wrong parameter in the targets
			response = ResponseEntity.badRequest()
					.body(new ErrorMessage(String.format("Associations not %s: wrong parameters", messageType)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (!targetExistsByNameAndType(groupName, groupType)) {
			// case group name does not exist in database
			response = ResponseEntity.badRequest()
					.body(new ErrorMessage(String.format("Associations not %s: group does not exist", messageType)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (targets.stream().anyMatch(t -> !targetExistsByNameAndType(t.getName(), targetType))) {
			// case there is one of the target which does not exist
			response = ResponseEntity.badRequest().body(new ErrorMessage(String.format(
					"Associations not %s: one of the member does not exist or does not have the correct target type:%s",
					messageType, targetType.getCode())));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (containsAGroup(targets)) {
			// case there is one of the target which is a group
			response = ResponseEntity.badRequest().body(
					new ErrorMessage(String.format("Associations not %s: one of the member is a group", messageType)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}

		return response;
	}

	/**
	 * Check inputs for delete target
	 * @param targetName Name of the target
	 * @return if errors return response error message, null otherwise
	 */
	@Override
	public ResponseEntity<Object> checkParametersDeleteTarget(String targetName, Instant tStart) {

		ResponseEntity<Object> response = null;
		if (targetName == null || targetName.trim().isEmpty()) {
			// case there is an error in the name of the target: empty or not filled
			response = ResponseEntity.badRequest().body(new ErrorMessage("Delete not done: wrong parameters"));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (!targetRepository.existsByNameIgnoreCase(targetName)) {
			// case target not existing
			response = ResponseEntity.badRequest().body(new ErrorMessage("Delete not done: target not existing"));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}

		return response;
	}

	/**
	 * Delete target
	 * @param target Target to delete
	 */
	@Override
	public void deleteTarget(TargetEntity target) {
		// Delete target
		targetRepository.delete(target);
	}

	/**
	 * Retrieve page target entities depending on the filters
	 * @param hasFilterInputBelongToMemberOf Input in the filter of the column
	 * BelongToMember has been set. Start the search filter on this column only if input
	 * has more than 2 characters
	 * @param idsFilterBelongToMemberOf Ids of the targets to look for if the filter
	 * BelongToMemberOf has an input
	 * @param targetName target name
	 * @param targetType target type
	 * @param pageable Pageable
	 * @return Page target entities found
	 */
	@Override
	public Page<TargetEntity> retrieveTargets(boolean hasFilterInputBelongToMemberOf,
			Set<Long> idsFilterBelongToMemberOf, String targetName, TargetType targetType, Pageable pageable) {
		Page<TargetEntity> targetsFound;

		// Check which filters have inputs
		boolean checkFiltersTargetNameTypeEmpty = (targetName == null || targetName.trim().isEmpty())
				&& targetType == null;
		boolean checkFiltersTargetNameNotEmptyAndTypeEmpty = targetName != null && !targetName.trim().isEmpty()
				&& targetType == null;

		// Case no input in the filter BelongToMemberOf
		if (idsFilterBelongToMemberOf.isEmpty() && !hasFilterInputBelongToMemberOf) {
			if (checkFiltersTargetNameTypeEmpty) {
				targetsFound = targetRepository.findAll(pageable);
			}
			else if (checkFiltersTargetNameNotEmptyAndTypeEmpty) {
				targetsFound = targetRepository.findByNameContainingIgnoreCase(targetName, pageable);
			}
			else {
				targetsFound = targetRepository.findByNameContainingIgnoreCaseAndType(targetName, targetType, pageable);
			}
		}
		else {
			// Case inputs in the filter BelongToMemberOf
			if (checkFiltersTargetNameTypeEmpty) {
				targetsFound = targetRepository.findByIdIn(idsFilterBelongToMemberOf, pageable);
			}
			else if (checkFiltersTargetNameNotEmptyAndTypeEmpty) {
				targetsFound = targetRepository.findByNameContainingIgnoreCaseAndIdIn(targetName,
						idsFilterBelongToMemberOf, pageable);
			}
			else {
				targetsFound = targetRepository.findByNameContainingIgnoreCaseAndTypeAndIdIn(targetName, targetType,
						idsFilterBelongToMemberOf, pageable);
			}
		}

		return targetsFound;
	}

	/**
	 * Count number target entities matching depending on the filters
	 * @param hasFilterInputBelongToMemberOf Input in the filter of the column
	 * BelongToMember has been set. Start the search filter on this column only if input
	 * has more than 2 characters
	 * @param idsFilterBelongToMemberOf Ids of the targets to look for if the filter
	 * BelongToMemberOf has an input
	 * @param targetName target name
	 * @param targetType target type
	 * @return number target entities matching depending on the filters
	 */
	@Override
	public int countTargetEntities(boolean hasFilterInputBelongToMemberOf, Set<Long> idsFilterBelongToMemberOf,
			String targetName, TargetType targetType) {
		int count;

		// Check which filters have inputs
		boolean checkFiltersTargetNameTypeEmpty = (targetName == null || targetName.trim().isEmpty())
				&& targetType == null;
		boolean checkFiltersTargetNameNotEmptyAndTypeEmpty = targetName != null && !targetName.trim().isEmpty()
				&& targetType == null;

		// Case no input in the filter BelongToMemberOf
		if (idsFilterBelongToMemberOf.isEmpty() && !hasFilterInputBelongToMemberOf) {
			if (checkFiltersTargetNameTypeEmpty) {
				count = (int) targetRepository.count();
			}
			else if (checkFiltersTargetNameNotEmptyAndTypeEmpty) {
				count = targetRepository.countByNameContainingIgnoreCase(targetName);
			}
			else {
				count = targetRepository.countByNameContainingIgnoreCaseAndType(targetName, targetType);
			}
		}
		else {
			// Case inputs in the filter BelongToMemberOf
			if (checkFiltersTargetNameTypeEmpty) {
				count = targetRepository.countByIdIn(idsFilterBelongToMemberOf);
			}
			else if (checkFiltersTargetNameNotEmptyAndTypeEmpty) {
				count = targetRepository.countByNameContainingIgnoreCaseAndIdIn(targetName, idsFilterBelongToMemberOf);
			}
			else {
				count = targetRepository.countByNameContainingIgnoreCaseAndTypeAndIdIn(targetName, targetType,
						idsFilterBelongToMemberOf);
			}
		}
		return count;
	}

	/**
	 * Retrieve targets by name in parameter
	 * @param name Name to look for
	 * @return Targets found
	 */
	@Override
	public List<TargetEntity> retrieveTargetsContainingName(String name) {
		return targetRepository.findByNameContainingIgnoreCase(name);
	}

	/**
	 * Count targets by name in parameter
	 * @param name Name to look for
	 * @return number targets found
	 */
	@Override
	public int countTargetsContainingName(String name) {
		return targetRepository.countByNameContainingIgnoreCase(name);
	}

}
