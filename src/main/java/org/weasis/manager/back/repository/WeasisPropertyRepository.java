package org.weasis.manager.back.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.weasis.manager.back.entity.WeasisPropertyEntity;

@Repository
public interface WeasisPropertyRepository extends JpaRepository<WeasisPropertyEntity, Long> {

}
