package org.weasis.manager.back.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.GroupEntityPK;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.repository.GroupRepository;
import org.weasis.manager.back.service.GroupService;

/**
 * Service managing the groups
 */
@Service
@Transactional
@Slf4j
public class GroupServiceImpl implements GroupService {

	// Repositories
	private final GroupRepository groupRepository;

	@Autowired
	public GroupServiceImpl(GroupRepository groupRepository) {
		this.groupRepository = groupRepository;
	}

	@Override
	public List<GroupEntity> retrieveGroupsByMember(TargetEntity member) {
		log.debug("retrieveGroupsByMember");
		// Retrieve the different groups from DB
		return groupRepository
				.findByGroupEntityPKMemberId(Objects.nonNull(member) ? member.getId() : null);
	}

	@Override
	public List<GroupEntity> retrieveGroupsByGroup(TargetEntity group) {
		log.debug("retrieveGroupsByGroup");
		// Retrieve the different groups from DB
		return groupRepository
				.findByGroupEntityPKGroupId(Objects.nonNull(group) ? group.getId() : null);
	}

	@Override
	public List<GroupEntity> createGroupAssociation(TargetEntity groupEntity, List<TargetEntity> targetEntities) {
		log.debug("createGroupAssociation");

		// Create the group association
		List<GroupEntity> groups = targetEntities.stream().map(t -> createGroup(groupEntity, t))
				.collect(Collectors.toList());

		// Save in database
		return groupRepository.saveAll(groups);
	}

	@Override
	public GroupEntity createGroup(TargetEntity group, TargetEntity target) {
		GroupEntity groupEntity = new GroupEntity();
		GroupEntityPK groupEntityPK = new GroupEntityPK();
		groupEntityPK.setGroupId(group.getId());
		groupEntityPK.setMemberId(target.getId());
		groupEntity.setGroupEntityPK(groupEntityPK);
		return groupEntity;
	}

	@Override
	public void deleteGroupAssociation(TargetEntity group) {
		log.debug("deleteGroupAssociation");

		// Find associations to delete
		List<GroupEntity> groupAssociationsToDelete = groupRepository.findByGroupEntityPKGroupId(group.getId());

		// Delete associations
		groupRepository.deleteAll(groupAssociationsToDelete);
	}

	@Override
	public void deleteMemberAssociation(TargetEntity member) {
		log.debug("deleteMemberAssociation");

		// Find associations to delete
		List<GroupEntity> groupAssociationsToDelete = groupRepository.findByGroupEntityPKMemberId(member.getId());

		// Delete associations
		groupRepository.deleteAll(groupAssociationsToDelete);
	}

	@Override
	public void deleteMembers(TargetEntity group, List<TargetEntity> members) {
		log.debug("deleteMembers");

		// Create the group association
		List<GroupEntity> groupEntities = members.stream().map(t -> createGroup(group, t)).collect(Collectors.toList());

		// Delete in database
		groupRepository.deleteAll(groupEntities);
	}

	@Override
	public void deleteGroups(TargetEntity member, List<TargetEntity> groups) {
		log.debug("deleteGroups");

		// Create the group association
		List<GroupEntity> groupEntities = groups.stream().map(g -> createGroup(g, member)).collect(Collectors.toList());

		// Delete in database
		groupRepository.deleteAll(groupEntities);
	}

}
