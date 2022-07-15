package org.weasis.manager.back.service;

import java.util.List;
import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.TargetEntity;

public interface GroupService {

	List<GroupEntity> retrieveGroupsByMember(TargetEntity member);

	List<GroupEntity> retrieveGroupsByGroup(TargetEntity group);

	List<GroupEntity> createGroupAssociation(TargetEntity groupEntity, List<TargetEntity> targetEntities);

	GroupEntity createGroup(TargetEntity group, TargetEntity target);

	void deleteGroupAssociation(TargetEntity group);

	void deleteMemberAssociation(TargetEntity member);

	void deleteMembers(TargetEntity group, List<TargetEntity> members);

	void deleteGroups(TargetEntity member, List<TargetEntity> groups);

}
