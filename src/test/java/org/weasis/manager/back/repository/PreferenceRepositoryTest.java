package org.weasis.manager.back.repository;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.weasis.manager.back.entity.ModuleEntity;
import org.weasis.manager.back.entity.PreferenceEntity;
import org.weasis.manager.back.entity.ProfileEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;

@DataJpaTest
class PreferenceRepositoryTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(PreferenceRepositoryTest.class);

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
    void shouldSaveAndFindARecord() {
        // Create an entity to save
        PreferenceEntity entity = buildPreference();

        // Save the entity
        LOGGER.info("Saving entity Preference with user [{}]", entity.getTarget().getName());
        entity = preferenceRepository.save(entity);

        // Test Save
        assertEquals("TARGET", entity.getTarget().getName());
        assertNotNull(entity.getId());
        LOGGER.info("Entity Preference with user [{}] and id [{}] saved", entity.getTarget().getName(), entity.getId());

        // Find By Id
        Optional<PreferenceEntity> foundByIdOpt = preferenceRepository.findById(entity.getId());

        // Test Find by Id
        assertTrue(foundByIdOpt.isPresent());
        LOGGER.info("Entity Preference found with user [{}] and id [{}]", foundByIdOpt.get().getTarget().getName(), foundByIdOpt.get().getId());
        assertEquals(entity.getId(), foundByIdOpt.get().getId());
    }

    /**
     * Test find all.
     */
    @Test
    void shouldFindAllRecords() {
        // Create an entity to save
        PreferenceEntity entity = buildPreference();

        LOGGER.info("Saving entity Preference with user [{}]", entity.getTarget().getName());
        preferenceRepository.saveAndFlush(entity);

        // Find all
        List<PreferenceEntity> all = preferenceRepository.findAll();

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

        String initialText = "Target";
        String modifiedText = "ModifiedText";

        // Create an entity to save
        PreferenceEntity entity = buildPreference();

        // Save the entity
        LOGGER.info("Saving entity Preference with user [{}]", entity.getTarget().getName());
        entity = preferenceRepository.save(entity);
        LOGGER.info("Id of the entity Preference with user [{}]", entity.getId());

        // Test Save
        assertNotNull(entity);
        assertEquals("TARGET", entity.getTarget().getName());

        // Modify the record
        entity.getTarget().setName(modifiedText);
        LOGGER.info("Modify entity Preference user [{}] to [{}]", initialText, modifiedText);
        PreferenceEntity entityModified = preferenceRepository.save(entity);

        // Test Modify
        assertNotNull(entityModified);
        assertEquals(entity.getId(), entityModified.getId());
        assertEquals("MODIFIEDTEXT", entityModified.getTarget().getName());
        LOGGER.info("User of the entity Preference with id [{}]: [{}]", entityModified.getId(), entityModified.getTarget().getName());
    }

    /**
     * Test delete record.
     */
    @Test
    void shouldDeleteRecord() {
        // Create an entity to save
        PreferenceEntity entity = buildPreference();

        // Save the entity
        LOGGER.info("Saving entity Preference with user [{}]", entity.getTarget().getName());
        entity = preferenceRepository.save(entity);

        // Retrieve the entity
        Optional<PreferenceEntity> foundByIdOpt = preferenceRepository.findById(entity.getId());

        // Test Find by Id
        assertTrue(foundByIdOpt.isPresent());

        // Delete the entity
        entity = foundByIdOpt.get();
        Long id = entity.getId();
        LOGGER.info("Deleting entity with id [{}]", id);
        preferenceRepository.delete(entity);

        // Test Delete
        foundByIdOpt = preferenceRepository.findById(id);
        LOGGER.info("Is deleted entity with id [{}] present: [{}]", id, foundByIdOpt.isPresent());
        assertFalse(foundByIdOpt.isPresent());
    }

    /**
     * Test the findDistinctHostNames method
     */
    // TODO differently because use of targetentity
//    @Test
//    void shouldFindDistinctHostNames() {
//        // Save 2 entities with same host names

//        // Create an entity to save
//        PreferenceEntity entityOne = buildPreference("host_test");
//        PreferenceEntity entityTwo = buildPreference("host_test");

//        // Save the entity
//        LOGGER.info("Saving entity Preference with user [{}]", entityOne.getTarget());
//        LOGGER.info("Saving entity Preference with user [{}]", entityTwo.getTarget());
//        preferenceRepository.saveAndFlush(entityOne);
//        preferenceRepository.saveAndFlush(entityTwo);

//        // Get all host names
//        List<String> distinctHostNames = preferenceRepository.findDistinctHostNames();

//        // Check we have some values in DB
//        assertTrue(distinctHostNames.size() > 0);

//        // Count the number of occurence
//        Map<String, Long> counts = distinctHostNames.stream().collect(Collectors.groupingBy(e -> e, Collectors.counting()));

//        // Check no duplicates
//        assertTrue(counts.values().stream().allMatch(nbOccurence -> nbOccurence == 1));

//        // Check starting by host_
//        assertTrue(distinctHostNames.stream().allMatch(h -> h.startsWith("host_")));
//    }

    /**
     * Test the findDistinctHostNames method
     */
    // TODO differently because use of targetentity
//    @Test
//    void shouldFindDistinctUserNames() {
//        // Save 2 entities with same user names
//
//        // Create an entity to save
//        PreferenceEntity entityOne = buildPreference("user_test");
//        PreferenceEntity entityTwo = buildPreference("user_test");
//
//        // Save the entity
//        LOGGER.info("Saving entity Preference with user [{}]", entityOne.getTarget());
//        LOGGER.info("Saving entity Preference with user [{}]", entityTwo.getTarget());
//        preferenceRepository.saveAndFlush(entityOne);
//        preferenceRepository.saveAndFlush(entityTwo);
//
//        // Get all host names
//        List<String> distinctUserNames = preferenceRepository.findDistinctUserNames();
//
//        // Check we have some values in DB
//        assertTrue(distinctUserNames.size() > 0);
//
//        // Count the number of occurence
//        Map<String, Long> counts = distinctUserNames.stream().collect(Collectors.groupingBy(e -> e, Collectors.counting()));
//
//        // Check no duplicates
//        assertTrue(counts.values().stream().allMatch(nbOccurence -> nbOccurence == 1));
//
//        // Check not starting by host_
//        assertTrue(distinctUserNames.stream().noneMatch(u -> u.startsWith("host_")));
//    }


    /**
     * Test the existsByWeaPrefCUser method
     */
    @Test
    void shouldCheckIfUserExist() {

        // Create an entity to save
        PreferenceEntity entity = buildPreference();

        // Save the entity
        LOGGER.info("Saving entity Preference with user [{}]", entity.getTarget().getName());
        entity = preferenceRepository.saveAndFlush(entity);

        // Check if user exists
        assertTrue(preferenceRepository.existsByTargetName("TARGET"));

        // Delete the user
        preferenceRepository.delete(entity);
        preferenceRepository.flush();

        // Check if user exists
        assertFalse(preferenceRepository.existsByTargetName("TARGET"));
    }

}