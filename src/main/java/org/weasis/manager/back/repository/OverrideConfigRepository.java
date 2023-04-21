package org.weasis.manager.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntityPK;

/**
 * Repository for the entity OverrideConfig.
 */
@Repository
public interface OverrideConfigRepository extends JpaRepository<OverrideConfigEntity, OverrideConfigEntityPK>,
		JpaSpecificationExecutor<OverrideConfigEntity> {

	/**
	 * Check that the package version (ex: xx.xx.xx-QUALIFIER)/ config (ex:3d) / target
	 * exists in the OverrideConfig repository
	 * @param packageVersionId Package version to evaluate
	 * @param launchConfigId Launch Config to evaluate
	 * @param targetId Target to evaluate
	 * @return true if the override config exists
	 */
	boolean existsByPackageVersionIdAndLaunchConfigIdAndTargetId(Long packageVersionId, Long launchConfigId,
			Long targetId);

	OverrideConfigEntity findByPackageVersionIdAndLaunchConfigIdAndTargetId(Long packageVersionId, Long launchConfigId,
			Long targetId);

	OverrideConfigEntity findByPackageVersionIdAndLaunchConfigIdAndTargetName(Long packageVersionId,
			Long launchConfigId, String targetName);

}
