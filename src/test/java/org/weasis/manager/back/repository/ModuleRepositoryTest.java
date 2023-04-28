package org.weasis.manager.back.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.weasis.manager.back.entity.ModuleEntity;

@DataJpaTest
@Slf4j
class ModuleRepositoryTest {

	@Autowired
	private ModuleRepository repository;

	/**
	 * Test save and find by id.
	 */
	@Test
	void shouldSaveAndFindARecord() {
		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName("ModuleName");

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.save(entity);

		// Test Save
		assertEquals("ModuleName", entity.getName());
		assertNotNull(entity.getId());
		log.info("Entity Module with name [{}] and id [{}] saved", entity.getName(), entity.getId());

		// Find By Id
		Optional<ModuleEntity> foundByIdOpt = repository.findById(entity.getId());

		// Test Find by Id
		assertTrue(foundByIdOpt.isPresent());
		log.info("Entity Module found with name [{}] and id [{}]", foundByIdOpt.get().getName(),
				foundByIdOpt.get().getId());
		assertEquals(entity.getId(), foundByIdOpt.get().getId());
	}

	/**
	 * Test find all.
	 */
	@Test
	void shouldFindAllRecords() {
		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName("ModuleName");

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.saveAndFlush(entity);

		// Find all
		List<ModuleEntity> all = repository.findAll();

		// Test find all
		assertNotNull(all);
		assertTrue(all.size() > 0);
		assertEquals(1, all.size());
		log.info("Number of entities found [{}]", all.size());
	}

	/**
	 * Test modification of a record.
	 */
	@Test
	void shouldModifyRecord() {

		String initialText = "InitialText";
		String modifiedText = "ModifiedText";

		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName(initialText);

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.save(entity);
		log.info("Id of the entity Module with name [{}]", entity.getId());

		// Test Save
		assertNotNull(entity);
		assertEquals(initialText, entity.getName());

		// Modify the record
		entity.setName(modifiedText);
		log.info("Modify entity module name [{}] to [{}]", initialText, modifiedText);
		ModuleEntity entityModified = repository.save(entity);

		// Test Modify
		assertNotNull(entityModified);
		assertEquals(entity.getId(), entityModified.getId());
		assertEquals(modifiedText, entityModified.getName());
		log.info("Name of the entity Module with id [{}]: [{}]", entityModified.getId(), entityModified.getName());
	}

	/**
	 * Test delete record.
	 */
	@Test
	void shouldDeleteRecord() {
		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName("ModuleName");

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.save(entity);

		// Retrieve the entity
		Optional<ModuleEntity> foundByIdOpt = repository.findById(entity.getId());

		// Test Find by Id
		assertTrue(foundByIdOpt.isPresent());

		// Delete the entity
		entity = foundByIdOpt.get();
		Long id = entity.getId();
		log.info("Deleting entity with id [{}]", id);
		repository.delete(entity);

		// Test Delete
		foundByIdOpt = repository.findById(id);
		log.info("Is deleted entity with id [{}] present: [{}]", id, foundByIdOpt.isPresent());
		assertFalse(foundByIdOpt.isPresent());
	}

	/**
	 * Test method findByWeaModCNameStartsWith.
	 */
	@Test
	void shouldFindModulesStartingWithModuleName() {
		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName("prefered.test");

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.saveAndFlush(entity);

		List<ModuleEntity> modulesFound = repository.findByNameStartsWith("prefered.");

		// Test results
		assertTrue(modulesFound.stream().allMatch(m -> m.getName().startsWith("prefered.")));
		log.info("All module names start with requested prefix");
	}

	/**
	 * Test method findByWeaModCNameStartsWith.
	 */
	@Test
	void shouldFindModulesNotStartingWithModuleName() {
		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName("prefered.test");

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.saveAndFlush(entity);

		List<ModuleEntity> modulesFound = repository.findByNameNotLike("prefered.%");

		// Test results
		assertTrue(modulesFound.stream().noneMatch(m -> m.getName().startsWith("prefered.")));
		log.info("All module names start with requested prefix");
	}

	/**
	 * Test the existsByWeaModCName method
	 */
	@Test
	void shouldCheckIfModuleExist() {

		// Create an entity to save
		ModuleEntity entity = new ModuleEntity();
		entity.setName("ModuleName");

		// Save the entity
		log.info("Saving entity Module with name [{}]", entity.getName());
		entity = repository.saveAndFlush(entity);

		// Check if module exists
		assertTrue(repository.existsByName("ModuleName"));

		// Delete the module
		repository.delete(entity);
		repository.flush();

		// Check if module exists
		assertFalse(repository.existsByName("ModuleName"));
	}

}