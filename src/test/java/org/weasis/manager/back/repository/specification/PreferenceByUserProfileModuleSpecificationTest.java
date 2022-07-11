package org.weasis.manager.back.repository.specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.data.jpa.domain.Specification.where;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;
import org.weasis.manager.back.entity.ModuleEntity;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.ProfileEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.ModuleRepository;
import org.weasis.manager.back.repository.PreferenceRepository;
import org.weasis.manager.back.repository.ProfileRepository;
import org.weasis.manager.back.repository.TargetRepository;

@DataJpaTest
class PreferenceByUserProfileModuleSpecificationTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(PreferenceByUserProfileModuleSpecificationTest.class);

    @Autowired
    private PreferenceRepository preferenceRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private TargetRepository targetRepository;

    @BeforeEach
    public void init() {
        // Saving entities module and profile
        LOGGER.info("Saving entity module with name [{}]", "Module");
        ModuleEntity module = new ModuleEntity();
        module.setName("Module");
        moduleRepository.saveAndFlush(module);

        LOGGER.info("Saving entity profile with name [{}]", "Profile");
        ProfileEntity profile = new ProfileEntity();
        profile.setName("Profile");
        profileRepository.saveAndFlush(profile);

        LOGGER.info("Saving entity target with name [{}]", "Target");
        TargetEntity target = new TargetEntity();
        target.setName("Target");
        target.setType(TargetType.USER);
        targetRepository.saveAndFlush(target);
    }

    /**
     * Create a new preference entity
     *
     * @return the build preference entity
     */
    private PreferenceEntity buildPreference() {
        PreferenceEntity entity = new PreferenceEntity();
        entity.setTarget(targetRepository.findByNameIgnoreCase("Target"));
        entity.setModule(moduleRepository.findByName("Module"));
        entity.setProfile(profileRepository.findByName("Profile"));
        return entity;
    }

    /**
     * Test save and find by id.
     */
    @Test
    void shouldFindEntityWithSpecification() {
        // Create an entity to save
        PreferenceEntity entity = buildPreference();

        // Save the entity
        LOGGER.info("Saving entity Preference with user [{}]", entity.getTarget().getName());
        entity = preferenceRepository.saveAndFlush(entity);

        // Build the specification
        LOGGER.info("Building specification");
        Specification<PreferenceEntity> preferenceSpecification
                = new PreferenceByUserProfileModuleSpecification(targetRepository.findByNameIgnoreCase("Target").getId(),
                profileRepository.findByName("Profile").getId(),
                Arrays.asList(moduleRepository.findByName("Module").getId(), 2L));

        // Try to retrieve the preference with the specification
        LOGGER.info("Retrieving entities thanks to the specification built");
        List<PreferenceEntity> entitiesFound = preferenceRepository.findAll(where(preferenceSpecification));
        assertNotNull(entitiesFound);
        assertEquals(1, entitiesFound.size());
        PreferenceEntity entityFound = entitiesFound.get(0);
        assertNotNull(entityFound.getProfile());
        assertNotNull(entityFound.getModule());
        assertNotNull(entityFound.getTarget());
        assertEquals("Profile", entityFound.getProfile().getName());
        assertEquals("Module", entityFound.getModule().getName());
        assertEquals("TARGET", entityFound.getTarget().getName());
    }


}