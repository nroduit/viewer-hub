package org.weasis.manager.back.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.ModuleEntity;

/**
 * Repository for the entity Module.
 */
@Repository
public interface ModuleRepository extends JpaRepository<ModuleEntity, Long> {

    /**
     * Retrieve the module corresponding to the name in parameter
     *
     * @param moduleName Module name to look for
     * @return The module corresponding to the name in parameter
     */
    ModuleEntity findFirstByName(String moduleName);

    /**
     * Retrieve the list of modules starting with the name in parameter
     *
     * @param moduleName Module name to look for
     * @return Modules starting with the name in parameter
     */
    List<ModuleEntity> findByNameStartsWith(String moduleName);

    /**
     * Retrieve the list of modules not like the name in parameter
     *
     * @param moduleName Module name to look for
     * @return Modules not like the name in parameter
     */
    List<ModuleEntity> findByNameNotLike(String moduleName);

    /**
     * Retrieve the module corresponding to the name in parameter
     *
     * @param moduleName Module name
     * @return the module found
     */
    ModuleEntity findByName(String moduleName);

    /**
     * Check if the module corresponding to the name in parameter exists
     *
     * @param moduleName Module name to look for
     * @return true if the module with the given name exists
     */
    boolean existsByName(String moduleName);

}
