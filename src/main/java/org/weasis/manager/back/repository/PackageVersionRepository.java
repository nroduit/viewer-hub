package org.weasis.manager.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.PackageVersionEntity;

/**
 * Repository for the entity PackageVersion.
 */
@Repository
public interface PackageVersionRepository extends JpaRepository<PackageVersionEntity, Long> {

	/**
	 * Find by version number and qualifier
	 * @param version Version
	 * @param qualifier Qualifier
	 * @return PackageVersionEntity found
	 */
	PackageVersionEntity findByVersionNumberAndQualifier(String version, String qualifier);

}
