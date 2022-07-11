package org.weasis.manager.back.repository;

import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;

/**
 * Repository for the entity Target.
 */
@Repository
public interface TargetRepository extends JpaRepository<TargetEntity, Long> {

    /**
     * Find target entities matching the type in parameter
     *
     * @param type Target type filter
     * @return List of target entities matching the type in parameter
     */
    List<TargetEntity> findByType(TargetType type);

    /**
     * Find target entity by name
     *
     * @param targetName Target Name
     * @return Target entity found
     */
    TargetEntity findByNameIgnoreCase(String targetName);

    /**
     * Find target entity by name
     *
     * @param targetName Target Name
     * @return Target entity found
     */
    TargetEntity findByNameIgnoreCaseAndType(String targetName, TargetType targetType);

    /**
     * Find Target by names
     *
     * @param targetNames Target names to look for
     * @return List of Target found
     */
    List<TargetEntity> findByNameIn(List<String> targetNames);

    /**
     * Find target entities by name containing parameter ignoring case
     *
     * @param targetName Target Name
     * @param pageable   Pageable
     * @return Target entities found
     */
    Page<TargetEntity> findByNameContainingIgnoreCase(String targetName, Pageable pageable);

    /**
     * Find target entities by name containing parameter ignoring case
     *
     * @param targetName Target Name
     * @return Target entities found
     */
    List<TargetEntity> findByNameContainingIgnoreCase(String targetName);

    /**
     * Find target entities by name containing parameter ignoring case and target type
     *
     * @param targetName Target Name
     * @param targetType Target Type
     * @param pageable   Pageable
     * @return Target entities found
     */
    Page<TargetEntity> findByNameContainingIgnoreCaseAndType(String targetName, TargetType targetType,
                                                             Pageable pageable);

    /**
     * Find targets depending on ids in parameter
     *
     * @param idsFilterBelongToMemberOf Ids to look for
     * @param pageable                  Pageable
     * @return Target entities found
     */
    Page<TargetEntity> findByIdIn(Set<Long> idsFilterBelongToMemberOf, Pageable pageable);

    /**
     * Find target entities by name containing parameter ignoring case and on ids in parameter
     *
     * @param targetName                Target Name
     * @param idsFilterBelongToMemberOf Ids to look for
     * @param pageable                  Pageable
     * @return Target entities found
     */
    Page<TargetEntity> findByNameContainingIgnoreCaseAndIdIn(String targetName, Set<Long> idsFilterBelongToMemberOf,
                                                             Pageable pageable);

    /**
     * Find target entities by name containing parameter ignoring case and target type and on ids in parameter
     *
     * @param targetName                Target Name
     * @param targetType                Target Type
     * @param idsFilterBelongToMemberOf Ids to look for
     * @param pageable                  Pageable
     * @return Target entities found
     */
    Page<TargetEntity> findByNameContainingIgnoreCaseAndTypeAndIdIn(String targetName, TargetType targetType,
                                                                    Set<Long> idsFilterBelongToMemberOf,
                                                                    Pageable pageable);

    /**
     * Check if the target corresponding to the name in parameter exists
     *
     * @param targetName Target name to look for
     * @return true if the target with the given target name exists
     */
    boolean existsByNameIgnoreCase(String targetName);

    /**
     * Check if the target corresponding to the name and type in parameter exists
     *
     * @param targetName Target name to look for
     * @param targetType Type to look for
     * @return true if the target with the given target name and target type exists
     */
    boolean existsByNameIgnoreCaseAndType(String targetName, TargetType targetType);

    /**
     * Count the number of target entities by name containing parameter ignoring case
     *
     * @param targetName Target Name
     * @return number of target entities found
     */
    int countByNameContainingIgnoreCase(String targetName);

    /**
     * Count the number of target entities by name containing parameter ignoring case and target type
     *
     * @param targetName Target Name
     * @param targetType Target Type
     * @return Target entities found
     */
    int countByNameContainingIgnoreCaseAndType(String targetName, TargetType targetType);

    /**
     * Count the number of target entities by ids in parameter
     *
     * @param idsFilterBelongToMemberOf Ids to look for
     * @return Target entities found
     */
    int countByIdIn(Set<Long> idsFilterBelongToMemberOf);

    /**
     * Count the number of target entities by ids in parameter and by name containing parameter ignoring case
     *
     * @param targetName                Target Name
     * @param idsFilterBelongToMemberOf Ids to look for
     * @return Target entities found
     */
    int countByNameContainingIgnoreCaseAndIdIn(String targetName, Set<Long> idsFilterBelongToMemberOf);

    /**
     * Count the number of target entities by ids in parameter, by name containing parameter ignoring case and target type
     *
     * @param targetName                Target Name
     * @param targetType                Target Type
     * @param idsFilterBelongToMemberOf Ids to look for
     * @return Target entities found
     */
    int countByNameContainingIgnoreCaseAndTypeAndIdIn(String targetName, TargetType targetType,
                                                      Set<Long> idsFilterBelongToMemberOf);
}
