package org.weasis.manager.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.I18nEntity;

/**
 * Repository for the entity I18n.
 */
@Repository
public interface I18nRepository extends JpaRepository<I18nEntity, Long>, JpaSpecificationExecutor<I18nEntity> {

}
