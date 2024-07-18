package org.weasis.manager.back.service;

import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.TargetEntity;

import java.util.List;

public interface GroupService {

	/**
	 * Returns the list of group entities for a member in parameter
	 * @param member Target member
	 * @return the list of group entities for a group in parameter
	 */
	List<GroupEntity> retrieveGroupsByMember(TargetEntity member);

	/**
	 * Returns the list of group entities for a group in parameter
	 * @param group Group to look for
	 * @return the list of group entities for a group in parameter
	 */
	List<GroupEntity> retrieveGroupsByGroup(TargetEntity group);

	/**
	 * Associate a list of targets to a group
	 * @param groupEntity Group entity
	 * @param targetEntities Targets entities
	 * @return List of groups created
	 */
	List<GroupEntity> createGroupAssociation(TargetEntity groupEntity, List<TargetEntity> targetEntities);

	/**
	 * Create a group entity
	 * @param group Target group
	 * @param target Target member
	 * @return Group created
	 */
	GroupEntity createGroup(TargetEntity group, TargetEntity target);

	/**
	 * Delete all the group association where the target group in parameter is the group
	 * of the association
	 * @param group Group to look for
	 */
	void deleteGroupAssociation(TargetEntity group);

	/**
	 * Delete all the group association where the target member in parameter is the member
	 * of the association
	 * @param member Member to look for
	 */
	void deleteMemberAssociation(TargetEntity member);

	/**
	 * Delete members of the group in parameters
	 * @param group Group
	 * @param members Members to delete
	 */
	void deleteMembers(TargetEntity group, List<TargetEntity> members);

	/**
	 * Delete groups where the member in parameter belongs to
	 * @param member Member
	 * @param groups Groups to delete
	 */
	void deleteGroups(TargetEntity member, List<TargetEntity> groups);

}
