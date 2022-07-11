package org.weasis.manager.back.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.PreferenceEntity;

/**
 * Repository for the entity Preference.
 */
@Repository
public interface PreferenceRepository extends JpaRepository<PreferenceEntity, Long>, JpaSpecificationExecutor {

    /**
     * Retrieve the list of distinct host names
     *
     * @return List of distinct host names
     */
    // TODO: replace by call of repo target with filter on type host and stream.distinct() on list
//    @Query("SELECT DISTINCT target FROM PreferenceEntity WHERE target LIKE 'host_%'")
//    List<String> findDistinctHostNames();

    /**
     * Retrieve the list of distinct user names
     *
     * @return List of distinct user names
     */
    // TODO: replace by call of repo target with filter on type user and stream.distinct() on list
//    @Query("SELECT DISTINCT target FROM PreferenceEntity WHERE target NOT LIKE 'host_%'")
//    List<String> findDistinctUserNames();

    /**
     * Get all the PreferenceEntity with target name in parameter
     *
     * @param targetName Target name to look for
     * @return List of preference entities matching the target name in parameter
     */
    // TODO to test TargetEntity -> Name
    List<PreferenceEntity> findByTargetName(String targetName);

    /**
     * Check if the preference corresponding to the name in parameter exists
     *
     * @param targetName Preference name to look for
     * @return true if the preference with the given username exists
     */
    // TODO to test
    boolean existsByTargetName(String targetName);
}
