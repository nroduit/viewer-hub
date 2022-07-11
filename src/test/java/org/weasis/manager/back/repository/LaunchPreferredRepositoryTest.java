package org.weasis.manager.back.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.enums.PreferredType;

@DataJpaTest
class LaunchPreferredRepositoryTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(LaunchPreferredRepositoryTest.class);

    @Autowired
    private LaunchPreferredRepository repository;

    /**
     * Test save and find by id.
     */
    @Test
    void shouldSaveAndFindARecord() {
        // Create an entity to save
        LaunchPreferredEntity entity = new LaunchPreferredEntity();
        entity.setName("Name");
        entity.setType(PreferredType.PROPERTY.getCode());

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.save(entity);

        // Test Save
        assertEquals("Name", entity.getName());
        assertNotNull(entity.getId());
        LOGGER.info("Entity with name [{}] and id [{}] saved", entity.getName(), entity.getId());

        // Find By Id
        Optional<LaunchPreferredEntity> foundByIdOpt = repository.findById(entity.getId());

        // Test Find by Id
        assertTrue(foundByIdOpt.isPresent());
        LOGGER.info("Entity found with name [{}] and id [{}]", foundByIdOpt.get().getName(),
                foundByIdOpt.get().getId());
        assertEquals(entity.getId(), foundByIdOpt.get().getId());
    }

    /**
     * Test find all.
     */
    @Test
    void shouldFindAllRecords() {
        // Create an entity to save
        LaunchPreferredEntity entity = new LaunchPreferredEntity();
        entity.setName("Name");
        entity.setType(PreferredType.PROPERTY.getCode());

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.saveAndFlush(entity);

        // Find all
        List<LaunchPreferredEntity> all = repository.findAll();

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

        String initialText = "InitialText";
        String modifiedText = "ModifiedText";

        // Create an entity to save
        LaunchPreferredEntity entity = new LaunchPreferredEntity();
        entity.setName(initialText);
        entity.setType(PreferredType.PROPERTY.getCode());

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.save(entity);
        LOGGER.info("Id of the entity with name [{}]", entity.getId());

        // Test Save
        assertNotNull(entity);
        assertEquals(initialText, entity.getName());

        // Modify the record
        entity.setName(modifiedText);
        LOGGER.info("Modify entity name [{}] to [{}]", initialText, modifiedText);
        LaunchPreferredEntity entityModified = repository.save(entity);

        // Test Modify
        assertNotNull(entityModified);
        assertEquals(entity.getId(), entityModified.getId());
        assertEquals(modifiedText, entityModified.getName());
        LOGGER.info("Name of the entity with id [{}]: [{}]", entityModified.getId(), entityModified.getName());
    }

    /**
     * Test delete record.
     */
    @Test
    void shouldDeleteRecord() {
        // Create an entity to save
        LaunchPreferredEntity entity = new LaunchPreferredEntity();
        String name = "Name";
        entity.setName(name);
        entity.setType(PreferredType.PROPERTY.getCode());

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.save(entity);

        // Retrieve the entity
        Optional<LaunchPreferredEntity> foundByIdOpt = repository.findById(entity.getId());

        // Test Find by Id
        assertTrue(foundByIdOpt.isPresent());

        // Delete the entity
        entity = foundByIdOpt.get();
        Long id = entity.getId();
        LOGGER.info("Deleting entity with id [{}]", id);
        repository.delete(entity);

        // Test Delete
        foundByIdOpt = repository.findById(id);
        LOGGER.info("Is deleted entity with id [{}] present: [{}]", id, foundByIdOpt.isPresent());
        assertFalse(foundByIdOpt.isPresent());
    }

    /**
     * Test findByName method
     */
    @Test
    void shouldFindPreferredByName() {
        // Create entity
        LaunchPreferredEntity launchPreferedEntity = new LaunchPreferredEntity();
        launchPreferedEntity.setName("Name");
        launchPreferedEntity.setType(PreferredType.PROPERTY.getCode());

        LOGGER.info("Saving entity with name [{}]", launchPreferedEntity.getName());
        launchPreferedEntity = repository.saveAndFlush(launchPreferedEntity);

        // Retrieve entity
        LaunchPreferredEntity entity = repository.findByName("Name");

        // Test result
        assertEquals(launchPreferedEntity.getId(), entity.getId());
        assertEquals(launchPreferedEntity.getName(), entity.getName());
    }


    /**
     * Test findByType method
     */
    @Test
    public void shouldFindPreferedByType() {
        // Create entity
        LaunchPreferredEntity launchPreferedEntityFirst = new LaunchPreferredEntity();
        launchPreferedEntityFirst.setName("Name First");
        launchPreferedEntityFirst.setType(PreferredType.PROPERTY.getCode());

        LOGGER.info("Saving entity with name [{}]", launchPreferedEntityFirst.getName());
        launchPreferedEntityFirst = repository.saveAndFlush(launchPreferedEntityFirst);

        // Create entity
        LaunchPreferredEntity launchPreferedEntitySecond = new LaunchPreferredEntity();
        launchPreferedEntitySecond.setName("Name Second");
        launchPreferedEntitySecond.setType(PreferredType.PROPERTY.getCode());

        LOGGER.info("Saving entity with name [{}]", launchPreferedEntitySecond.getName());
        launchPreferedEntitySecond = repository.saveAndFlush(launchPreferedEntitySecond);

        // Retrieve entity
        List<LaunchPreferredEntity> entities = repository.findByType(PreferredType.PROPERTY.getCode());

        // Test result
        assertEquals(2, entities.size());
    }

    /**
     * Test method existsByName
     */
    @Test
    void shouldCheckExistByName() {
        // Create entity
        LaunchPreferredEntity entity = new LaunchPreferredEntity();
        entity.setName("Test");
        entity.setType("Type");

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        repository.saveAndFlush(entity);

        // Call service
        boolean exist = repository.existsByName("Test");

        // Test results
        assertTrue(exist);
    }

    /**
     * Test findByNameIn method
     */
    @Test
    void shouldFindLaunchPreferedByNames() {
        // Create entity
        LaunchPreferredEntity launchPreferedEntityFirst = new LaunchPreferredEntity();
        launchPreferedEntityFirst.setName("Name First");
        launchPreferedEntityFirst.setType("Type");
        LOGGER.info("Saving entity with name [{}]", launchPreferedEntityFirst.getName());
        launchPreferedEntityFirst = repository.saveAndFlush(launchPreferedEntityFirst);
        // Create entity
        LaunchPreferredEntity launchPreferedEntitySecond = new LaunchPreferredEntity();
        launchPreferedEntitySecond.setName("Name Second");
        launchPreferedEntitySecond.setType("Type");
        LOGGER.info("Saving entity with name [{}]", launchPreferedEntitySecond.getName());
        launchPreferedEntitySecond = repository.saveAndFlush(launchPreferedEntitySecond);

        // Retrieve entity
        List<LaunchPreferredEntity> entities = repository.findByNameIn(
                Arrays.asList(launchPreferedEntityFirst.getName(), launchPreferedEntitySecond.getName()));

        // Test result
        assertEquals(2, entities.size());
        assertEquals("Name First", entities.get(0).getName());
        assertEquals("Name Second", entities.get(1).getName());
    }

    /**
     * Test method existsByType
     */
    @Test
    public void shouldExistByType() {
        // Create entity
        LaunchPreferredEntity launchPreferedEntity = new LaunchPreferredEntity();
        launchPreferedEntity.setName("Name First");
        launchPreferedEntity.setType("Type");
        LOGGER.info("Saving entity with name [{}]", launchPreferedEntity.getName());
        launchPreferedEntity = repository.saveAndFlush(launchPreferedEntity);

        // Call repository
        assertTrue(repository.existsByType("Type"));
        assertFalse(repository.existsByType("NotExisting"));
    }
}