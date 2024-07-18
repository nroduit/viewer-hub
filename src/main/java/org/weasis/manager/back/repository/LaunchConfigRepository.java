package org.weasis.manager.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.LaunchConfigEntity;

import java.util.List;

/**
 * Repository for the entity Launch Config.
 */
@Repository
public interface LaunchConfigRepository extends JpaRepository<LaunchConfigEntity, Long> {

	/**
	 * Find config entity by name
	 * @param configName Config Name
	 * @return Config entity found
	 */
	LaunchConfigEntity findByName(String configName);

	/**
	 * Find config entity by name ignoring caase
	 * @param configName Config Name
	 * @return Config entity found
	 */
	LaunchConfigEntity findByNameIgnoreCase(String configName);

	/**
	 * Check if the LaunchConfig corresponding to the name in parameter exists
	 * @param name Name to look for
	 * @return true if the launch config with the given name exists
	 */
	boolean existsByName(String name);

	/**
	 * Find LaunchConfigs by names
	 * @param configNames Config names to look for
	 * @return List of LaunchConfig found
	 */
	List<LaunchConfigEntity> findByNameIn(List<String> configNames);

}
