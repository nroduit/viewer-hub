package org.weasis.manager.back.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchEntityPK;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.enums.TargetType;

@DataJpaTest
public class LaunchRepositoryTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(LaunchRepositoryTest.class);

    @Autowired
    private LaunchRepository launchRepository;
    @Autowired
    private TargetRepository targetRepository;
    @Autowired
    private LaunchPreferredRepository launchPreferredRepository;
    @Autowired
    private LaunchConfigRepository launchConfigRepository;

    /**
     * Test save and find by id.
     */
    @Test
    void shouldSaveAndFindARecord() {

        // Save the entity
        LaunchEntity entity = buildAndSaveGenericLaunchEntity();

        // Test Save
        assertEquals("LaunchConfigName",
         launchConfigRepository.findById(entity.getLaunchEntityPK().getLaunchConfigId()).get().getName());
        assertNotNull(entity.getLaunchEntityPK().getTargetId());
        assertNotNull(entity.getLaunchEntityPK().getLaunchConfigId());
        assertNotNull(entity.getLaunchEntityPK().getLaunchPreferredId());
        LOGGER.info("Entity with ids target/launchConfig/launchPrefered [{}] [{}] [{}] saved",
                entity.getLaunchEntityPK().getTargetId(), entity.getLaunchEntityPK().getLaunchConfigId(),
                entity.getLaunchEntityPK().getLaunchPreferredId());

        // Find By Id
        LaunchEntityPK launchEntityPK = new LaunchEntityPK();
        launchEntityPK.setTargetId(entity.getLaunchEntityPK().getTargetId());
        launchEntityPK.setLaunchConfigId(entity.getLaunchEntityPK().getLaunchConfigId());
        launchEntityPK.setLaunchPreferredId(entity.getLaunchEntityPK().getLaunchPreferredId());
        Optional<LaunchEntity> foundByIdOpt = launchRepository.findById(launchEntityPK);

        // Test Find by Id
        assertTrue(foundByIdOpt.isPresent());
        LOGGER.info("Entity found with with ids target/launchConfig/launchPrefered [{}] [{}] [{}]",
                foundByIdOpt.get().getLaunchEntityPK().getTargetId(),
                foundByIdOpt.get().getLaunchEntityPK().getLaunchConfigId(),
                foundByIdOpt.get().getLaunchEntityPK().getLaunchPreferredId());
        assertEquals(entity.getLaunchEntityPK().getTargetId(),
         foundByIdOpt.get().getLaunchEntityPK().getTargetId());
        assertEquals(entity.getLaunchEntityPK().getLaunchConfigId(),
         foundByIdOpt.get().getLaunchEntityPK().getLaunchConfigId());
        assertEquals(entity.getLaunchEntityPK().getLaunchPreferredId(),
                foundByIdOpt.get().getLaunchEntityPK().getLaunchPreferredId());
    }

    /**
     * Test find all.
     */
    @Test
    void shouldFindAllRecords() {
        // Save the entity
        buildAndSaveGenericLaunchEntity();

        // Find all
        List<LaunchEntity> all = launchRepository.findAll();

        // Test find all
        assertNotNull(all);
        assertTrue(all.size() > 0);
        assertEquals(1, all.size());
        LOGGER.info("Number of entities found [{}]", all.size());
    }


    /**
     * Test modification of a record.
     */
    @Test
    void shouldModifyRecord() {

        // Save the entity
        LaunchEntity entity = buildAndSaveGenericLaunchEntity();

        // Keep the primary key
        LaunchEntityPK launchEntityPK = new LaunchEntityPK();
        launchEntityPK.setTargetId(entity.getLaunchEntityPK().getTargetId());
        launchEntityPK.setLaunchConfigId(entity.getLaunchEntityPK().getLaunchConfigId());
        launchEntityPK.setLaunchPreferredId(entity.getLaunchEntityPK().getLaunchPreferredId());

        // Modify the record
        entity.setSelection("ModifiedText");
        LOGGER.info("Modify entity value to ModifiedText");
        LaunchEntity entityModified = launchRepository.saveAndFlush(entity);

        // Test Modify
        assertNotNull(entityModified);
        assertEquals(entity.getLaunchEntityPK().getTargetId(), entityModified.getLaunchEntityPK().getTargetId());
        assertEquals(entity.getLaunchEntityPK().getLaunchConfigId(),
         entityModified.getLaunchEntityPK().getLaunchConfigId());
        assertEquals(entity.getLaunchEntityPK().getLaunchPreferredId(),
         entityModified.getLaunchEntityPK().getLaunchPreferredId());
        assertEquals("ModifiedText", entityModified.getSelection());
        LOGGER.info("Name of the entity with id [{}]: [{}]", launchEntityPK, entityModified.getSelection());
    }

    /**
     * Test delete record.
     */
    @Test
    void shouldDeleteRecord() {
        // Save the entity
        LaunchEntity entity = buildAndSaveGenericLaunchEntity();

        // Retrieve the entity
        LaunchEntityPK launchEntityPK = new LaunchEntityPK();
        launchEntityPK.setTargetId(entity.getLaunchEntityPK().getTargetId());
        launchEntityPK.setLaunchConfigId(entity.getLaunchEntityPK().getLaunchConfigId());
        launchEntityPK.setLaunchPreferredId(entity.getLaunchEntityPK().getLaunchPreferredId());
        Optional<LaunchEntity> foundByIdOpt = launchRepository.findById(launchEntityPK);

        // Test Find by Id
        assertTrue(foundByIdOpt.isPresent());

        // Delete the entity
        entity = foundByIdOpt.get();
        // Long id = entity.getId();
        LOGGER.info("Deleting entity with id [{}]", launchEntityPK);
        launchRepository.delete(entity);

        // Test Delete
        foundByIdOpt = launchRepository.findById(launchEntityPK);
        LOGGER.info("Is deleted entity with id [{}] present: [{}]", launchEntityPK, foundByIdOpt.isPresent());
        assertFalse(foundByIdOpt.isPresent());
    }

    /**
     * Build a generic launch entity
     *
     * @return Generic Launch Entity saved
     */
    public static LaunchEntity buildLaunchEntity(Long targetId, String targetName, TargetType targetType,
                                                 Long configId, String configName, Long preferedId, String preferedName,
        PreferredType preferredType, String launchSelection) {
        TargetEntity targetEntity = new TargetEntity();
        targetEntity.setId(targetId);
        targetEntity.setName(targetName);
        targetEntity.setType(targetType);
        LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
        launchConfigEntity.setName(configName);
        launchConfigEntity.setId(configId);
        LaunchPreferredEntity launchPreferredEntity = new LaunchPreferredEntity();
        launchPreferredEntity.setName(preferedName);
        launchPreferredEntity.setId(preferedId);
        launchPreferredEntity.setType(preferredType.getCode());

        return buildLaunchEntityWithTargetLaunchConfigLaunchPrefered(targetEntity, launchConfigEntity,
                launchPreferredEntity, launchSelection);
    }

    /**
     * Build and save launch entity
     *
     * @param targetEntity         Target to save
     * @param launchConfigEntity   Launch Config to save
     * @param launchPreferedEntity Launch Prefered to save
     * @param selection            Selection to save
     * @return Saved Launch entity
     */
    private LaunchEntity buildAndSaveLaunchEntity(TargetEntity targetEntity, LaunchConfigEntity launchConfigEntity,
                                                  LaunchPreferredEntity launchPreferedEntity, String selection) {

        // Save entities
        targetEntity = targetRepository.saveAndFlush(targetEntity);
        launchConfigEntity = launchConfigRepository.saveAndFlush(launchConfigEntity);
        launchPreferedEntity = launchPreferredRepository.saveAndFlush(launchPreferedEntity);

        // Build primary key
        LaunchEntityPK launchEntityPK = new LaunchEntityPK();
        launchEntityPK.setTargetId(targetEntity.getId());
        launchEntityPK.setLaunchConfigId(launchConfigEntity.getId());
        launchEntityPK.setLaunchPreferredId(launchPreferedEntity.getId());

        // Build launch entity
        LaunchEntity launchEntity = new LaunchEntity();
        launchEntity.setLaunchEntityPK(launchEntityPK);
        launchEntity.setSelection(selection);

        // Save Launch Entity
        return launchRepository.saveAndFlush(launchEntity);
    }

    /**
     * Build launch entity
     *
     * @param targetEntity         Target to save
     * @param launchConfigEntity   Launch Config to save
     * @param launchPreferedEntity Launch Prefered to save
     * @param selection            Selection to save
     * @return Saved Launch entity
     */
    static LaunchEntity buildLaunchEntityWithTargetLaunchConfigLaunchPrefered(TargetEntity targetEntity,
                                                                              LaunchConfigEntity launchConfigEntity,
                                                                              LaunchPreferredEntity launchPreferedEntity,
                                                                              String selection) {
        // Build primary key
        LaunchEntityPK launchEntityPK = new LaunchEntityPK();
        launchEntityPK.setTargetId(targetEntity.getId());
        launchEntityPK.setLaunchConfigId(launchConfigEntity.getId());
        launchEntityPK.setLaunchPreferredId(launchPreferedEntity.getId());

        // Build launch entity
        LaunchEntity launchEntity = new LaunchEntity();
        launchEntity.setLaunchEntityPK(launchEntityPK);
        launchEntity.setSelection(selection);

        // Set associated entities
        launchEntity.setAssociatedTarget(targetEntity);
        launchEntity.setAssociatedConfig(launchConfigEntity);
        launchEntity.setAssociatedPreferred(launchPreferedEntity);

        // return Launch Entity
        return launchEntity;
    }

    /**
     * Build and save a generic launch entity
     *
     * @return Generic Launch Entity saved
     */
    private LaunchEntity buildAndSaveGenericLaunchEntity() {
        TargetEntity targetEntity = new TargetEntity();
        targetEntity.setName("TargetName");
        targetEntity.setType(TargetType.USER);
        LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
        launchConfigEntity.setName("LaunchConfigName");
        LaunchPreferredEntity launchPreferredEntity = new LaunchPreferredEntity();
        launchPreferredEntity.setName("LaunchPreferredName");
        launchPreferredEntity.setType(PreferredType.PROPERTY.getCode());

        return buildAndSaveLaunchEntity(targetEntity, launchConfigEntity, launchPreferredEntity, "selection");
    }

    /**
     * Test on method existsByLaunchEntityPKTargetId
     */
    @Test
    void shouldCheckExistsByLaunchEntityPKTargetId() {
        // Build launch
        LaunchEntity launch = LaunchRepositoryTest
                .buildLaunchEntity(867L, "TargetName", TargetType.USER, 1L, "LaunchConfigName", 1L, "PreferedName",
                        PreferredType.EXT_CFG, "LaunchSelection");

        // Save launch
        launchRepository.saveAndFlush(launch);

        // Check result
        assertTrue(launchRepository.existsByLaunchEntityPKTargetId(launch.getLaunchEntityPK().getTargetId()));
    }

    /**
     * Test on method existsByLaunchEntityPKLaunchConfigId
     */
    @Test
    void shouldCheckExistsByLaunchEntityPKLaunchConfigId() {
        // Build launch
        LaunchEntity launch = LaunchRepositoryTest
                .buildLaunchEntity(867L, "TargetName", TargetType.USER, 1L, "LaunchConfigName", 1L, "PreferedName",
                        PreferredType.EXT_CFG, "LaunchSelection");

        // Save launch
        launchRepository.saveAndFlush(launch);

        // Check result
        assertTrue(
                launchRepository.existsByLaunchEntityPKLaunchConfigId(launch.getLaunchEntityPK().getLaunchConfigId()));
    }

    /**
     * Test on method existsByLaunchEntityPKLaunchPreferedId
     */
    @Test
    void shouldCheckExistsByLaunchEntityPKLaunchPreferedId() {
        // Build launch
        LaunchEntity launch = LaunchRepositoryTest
                .buildLaunchEntity(867L, "TargetName", TargetType.USER, 1L, "LaunchConfigName", 1L, "PreferedName",
                        PreferredType.EXT_CFG, "LaunchSelection");

        // Save launch
        launchRepository.saveAndFlush(launch);

        // Check result
        assertTrue(launchRepository
                .existsByLaunchEntityPKLaunchPreferredId(launch.getLaunchEntityPK().getLaunchPreferredId()));
    }

    /**
     * Test on method findByLaunchEntityPKTargetId
     */
    @Test
    void shouldFindLaunchByTargetId(){
        // Build launch
        LaunchEntity launch = LaunchRepositoryTest
                .buildLaunchEntity(867L, "TargetName", TargetType.USER, 1L, "LaunchConfigName", 1L, "PreferedName",
                        PreferredType.EXT_CFG, "LaunchSelection");

        // Save launch
        launchRepository.saveAndFlush(launch);

        // Call method
        List<LaunchEntity> launchesFound =
                launchRepository.findByLaunchEntityPKTargetId(launch.getLaunchEntityPK().getTargetId());

        // Check result
        assertNotNull(launchesFound);
        assertFalse(launchesFound.isEmpty());
        assertEquals(launch, launchesFound.get(0));
    }

}