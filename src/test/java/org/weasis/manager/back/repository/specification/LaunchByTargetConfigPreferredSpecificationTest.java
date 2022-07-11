package org.weasis.manager.back.repository.specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.data.jpa.domain.Specification.where;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchEntityPK;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.LaunchPreferredRepository;
import org.weasis.manager.back.repository.LaunchRepository;
import org.weasis.manager.back.repository.TargetRepository;

@DataJpaTest
class LaunchByTargetConfigPreferredSpecificationTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(LaunchByTargetConfigPreferredSpecificationTest.class);

    @Autowired
    private LaunchRepository launchRepository;

    @Autowired
    private LaunchConfigRepository launchConfigRepository;

    @Autowired
    private LaunchPreferredRepository launchPreferredRepository;

    @Autowired
    private TargetRepository targetRepository;

    @BeforeEach
    public void init() {
        // Saving entities config / preferred / target
        // Config
        LOGGER.info("Saving entity config with name [{}]", "Config");
        LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
        launchConfigEntity.setName("Config");
        launchConfigRepository.saveAndFlush(launchConfigEntity);
        // Preferred
        LOGGER.info("Saving entity preferred with name [{}]", "Preferred");
        LaunchPreferredEntity launchPreferredEntity = new LaunchPreferredEntity();
        launchPreferredEntity.setName("Preferred");
        launchPreferredEntity.setType(PreferredType.PROPERTY.getCode());
        launchPreferredRepository.saveAndFlush(launchPreferredEntity);
        // Target
        LOGGER.info("Saving entity target with name [{}]", "Target");
        TargetEntity targetEntity = new TargetEntity();
        targetEntity.setName("Target");
        targetEntity.setType(TargetType.USER);
        targetRepository.saveAndFlush(targetEntity);
    }

    /**
     * Create a new launch entity
     *
     * @param selection Launch selection to set
     * @return the built launch entity
     */
    private LaunchEntity buildLaunch(String selection) {
        LaunchEntity entity = new LaunchEntity();
        entity.setSelection(selection);
        LaunchEntityPK launchEntityPK = new LaunchEntityPK();
        launchEntityPK.setTargetId(targetRepository.findByNameIgnoreCase("TARGET").getId());
        launchEntityPK.setLaunchConfigId(launchConfigRepository.findByName("Config").getId());
        launchEntityPK.setLaunchPreferredId(launchPreferredRepository.findByName("Preferred").getId());
        entity.setLaunchEntityPK(launchEntityPK);
        return entity;
    }

    /**
     * Test save and find by id.
     */
    @Test
    void shouldFindEntityWithSpecification() {
        // Create an entity to save
        LaunchEntity entity = buildLaunch("Launch");

        // Save the entity
        LOGGER.info("Saving entity Launch with selection [{}]", entity.getSelection());
        entity = launchRepository.saveAndFlush(entity);

        // Create the specification to query the launch table
        Specification<LaunchEntity> launchSpecification
                = new LaunchByTargetConfigPreferredSpecification(
                Collections.singletonList(targetRepository.findByNameIgnoreCase("TARGET")),
                Collections.singletonList(launchConfigRepository.findByName("Config")),
                Collections.singletonList(launchPreferredRepository.findByName("Preferred")));

        // Try to retrieve the preference with the specification
        LOGGER.info("Retrieving entities thanks to the specification built");
        List<LaunchEntity> entitiesFound = launchRepository.findAll(where(launchSpecification));

        // Test results
        assertNotNull(entitiesFound);
        assertEquals(1, entitiesFound.size());
        LaunchEntity entityFound = entitiesFound.get(0);
        assertNotNull(entityFound.getLaunchEntityPK());
        assertNotNull(entityFound.getSelection());
        assertEquals("Launch", entityFound.getSelection());
    }


}