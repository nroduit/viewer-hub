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
import org.weasis.manager.back.entity.LaunchConfigEntity;

@DataJpaTest
public class LaunchConfigRepositoryTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(LaunchConfigRepositoryTest.class);

    @Autowired
    private LaunchConfigRepository repository;

    /**
     * Test save and find by id.
     */
    @Test
    public void shouldSaveAndFindARecord() {
        // Create an entity to save
        LaunchConfigEntity entity = new LaunchConfigEntity();
        entity.setName("Name");

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.save(entity);

        // Test Save
        assertEquals("Name", entity.getName());
        assertNotNull(entity.getId());
        LOGGER.info("Entity with name [{}] and id [{}] saved", entity.getName(), entity.getId());

        // Find By Id
        Optional<LaunchConfigEntity> foundByIdOpt = repository.findById(entity.getId());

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
        LaunchConfigEntity entity = new LaunchConfigEntity();
        entity.setName("Name");

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.saveAndFlush(entity);

        // Find all
        List<LaunchConfigEntity> all = repository.findAll();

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
        LaunchConfigEntity entity = new LaunchConfigEntity();
        entity.setName(initialText);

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
        LaunchConfigEntity entityModified = repository.save(entity);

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
        LaunchConfigEntity entity = new LaunchConfigEntity();
        entity.setName("Name");

        // Save the entity
        LOGGER.info("Saving entity with name [{}]", entity.getName());
        entity = repository.save(entity);

        // Retrieve the entity
        Optional<LaunchConfigEntity> foundByIdOpt = repository.findById(entity.getId());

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
    void shouldFindConfigByName() {
        // Create entity
        LaunchConfigEntity launchConfigEntity = new LaunchConfigEntity();
        launchConfigEntity.setName("Name");

        LOGGER.info("Saving entity with name [{}]", launchConfigEntity.getName());
        launchConfigEntity = repository.saveAndFlush(launchConfigEntity);

        // Retrieve entity
        LaunchConfigEntity entity = repository.findByName("Name");

        // Test result
        assertEquals(launchConfigEntity.getId(), entity.getId());
        assertEquals(launchConfigEntity.getName(), entity.getName());
    }

    /**
     * Test findByNameIn method
     */
    @Test
    void shouldFindLaunchConfigByNames() {
        // Create entity
        LaunchConfigEntity launchConfigEntityFirst = new LaunchConfigEntity();
        launchConfigEntityFirst.setName("Name First");
        LOGGER.info("Saving entity with name [{}]", launchConfigEntityFirst.getName());
        launchConfigEntityFirst = repository.saveAndFlush(launchConfigEntityFirst);
        // Create entity
        LaunchConfigEntity launchConfigEntitySecond = new LaunchConfigEntity();
        launchConfigEntitySecond.setName("Name Second");
        LOGGER.info("Saving entity with name [{}]", launchConfigEntitySecond.getName());
        launchConfigEntitySecond = repository.saveAndFlush(launchConfigEntitySecond);

        // Retrieve entity
        List<LaunchConfigEntity> entities = repository
                .findByNameIn(Arrays.asList(launchConfigEntityFirst.getName(), launchConfigEntitySecond.getName()));

        // Test result
        assertEquals(2, entities.size());
        assertEquals("Name First", entities.get(0).getName());
        assertEquals("Name Second", entities.get(1).getName());
    }
}