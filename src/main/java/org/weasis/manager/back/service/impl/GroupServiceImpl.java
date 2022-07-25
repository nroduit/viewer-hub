package org.weasis.manager.back.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.GroupEntityPK;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.repository.GroupRepository;
import org.weasis.manager.back.service.GroupService;
import org.weasis.manager.back.util.MDCUtil;

/**
 * Service managing the groups
 */
@Service
@Transactional
public class GroupServiceImpl implements GroupService {

	private static final Logger LOGGER = LoggerFactory.getLogger(GroupServiceImpl.class);

	// Repositories
	private final GroupRepository groupRepository;

	@Autowired
	public GroupServiceImpl(GroupRepository groupRepository) {
		this.groupRepository = groupRepository;
	}

	/**
	 * Returns the list of group entities for a member in parameter
	 * @param member Target member
	 * @return the list of group entities for a group in parameter
	 */
	@Override
	public List<GroupEntity> retrieveGroupsByMember(TargetEntity member) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("retrieveGroupsByMember");

		// Retrieve the different groups from DB
		List<GroupEntity> results = groupRepository
				.findByGroupEntityPKMemberId(Objects.nonNull(member) ? member.getId() : null);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return results;
	}

	/**
	 * Returns the list of group entities for a group in parameter
	 * @param group Group to look for
	 * @return the list of group entities for a group in parameter
	 */
	@Override
	public List<GroupEntity> retrieveGroupsByGroup(TargetEntity group) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("retrieveGroupsByGroup");

		// Retrieve the different groups from DB
		List<GroupEntity> results = groupRepository
				.findByGroupEntityPKGroupId(Objects.nonNull(group) ? group.getId() : null);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return results;
	}

	/**
	 * Associate a list of targets to a group
	 * @param groupEntity Group entity
	 * @param targetEntities Targets entities
	 * @return List of groups created
	 */
	@Override
	public List<GroupEntity> createGroupAssociation(TargetEntity groupEntity, List<TargetEntity> targetEntities) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("createGroupAssociation");

		// Create the group association
		List<GroupEntity> groups = targetEntities.stream().map(t -> createGroup(groupEntity, t))
				.collect(Collectors.toList());

		// Save in database
		List<GroupEntity> groupsSaved = groupRepository.saveAll(groups);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return groupsSaved;
	}

	/**
	 * Create a group entity
	 * @param group Target group
	 * @param target Target member
	 * @return Group created
	 */
	@Override
	public GroupEntity createGroup(TargetEntity group, TargetEntity target) {
		GroupEntity groupEntity = new GroupEntity();
		GroupEntityPK groupEntityPK = new GroupEntityPK();
		groupEntityPK.setGroupId(group.getId());
		groupEntityPK.setMemberId(target.getId());
		groupEntity.setGroupEntityPK(groupEntityPK);
		return groupEntity;
	}

	/**
	 * Delete all the group association where the target group in parameter is the group
	 * of the association
	 * @param group Group to look for
	 */
	@Override
	public void deleteGroupAssociation(TargetEntity group) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("deleteGroupAssociation");

		// Find associations to delete
		List<GroupEntity> groupAssociationsToDelete = groupRepository.findByGroupEntityPKGroupId(group.getId());

		// Delete associations
		groupRepository.deleteAll(groupAssociationsToDelete);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
	}

	/**
	 * Delete all the group association where the target member in parameter is the member
	 * of the association
	 * @param member Member to look for
	 */
	@Override
	public void deleteMemberAssociation(TargetEntity member) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("deleteMemberAssociation");

		// Find associations to delete
		List<GroupEntity> groupAssociationsToDelete = groupRepository.findByGroupEntityPKMemberId(member.getId());

		// Delete associations
		groupRepository.deleteAll(groupAssociationsToDelete);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

	}

	/**
	 * Delete members of the group in parameters
	 * @param group Group
	 * @param members Members to delete
	 */
	@Override
	public void deleteMembers(TargetEntity group, List<TargetEntity> members) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("deleteMembers");

		// Create the group association
		List<GroupEntity> groupEntities = members.stream().map(t -> createGroup(group, t)).collect(Collectors.toList());

		// Delete in database
		groupRepository.deleteAll(groupEntities);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
	}

	/**
	 * Delete groups where the member in parameter belongs to
	 * @param member Member
	 * @param groups Groups to delete
	 */
	@Override
	public void deleteGroups(TargetEntity member, List<TargetEntity> groups) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("deleteGroups");

		// Create the group association
		List<GroupEntity> groupEntities = groups.stream().map(g -> createGroup(g, member)).collect(Collectors.toList());

		// Delete in database
		groupRepository.deleteAll(groupEntities);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
	}

}
