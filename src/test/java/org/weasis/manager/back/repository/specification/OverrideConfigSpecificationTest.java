package org.weasis.manager.back.repository.specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntityPK;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.OverrideConfigRepository;
import org.weasis.manager.back.repository.PackageVersionRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.front.views.override.component.OverrideConfigFilter;

@DataJpaTest
class OverrideConfigSpecificationTest {

	@Autowired
	private PackageVersionRepository packageVersionRepository;

	@Autowired
	private LaunchConfigRepository launchConfigRepository;

	@Autowired
	private TargetRepository targetRepository;

	@Autowired
	private OverrideConfigRepository overrideConfigRepository;

	@BeforeEach
	void setUp() {

		// -- First
		LaunchConfigEntity firstLaunchConfigEntity = new LaunchConfigEntity();
		firstLaunchConfigEntity.setName("firstLaunchConfig");
		PackageVersionEntity firstPackageVersionEntity = new PackageVersionEntity();
		firstPackageVersionEntity.setVersionNumber("1.0.0");
		firstPackageVersionEntity.setQualifier("-FIRST");
		TargetEntity firstGroup = new TargetEntity();
		firstGroup.setType(TargetType.USER_GROUP);
		firstGroup.setName("firstGroup");

		// -- Second
		LaunchConfigEntity secondLaunchConfigEntity = new LaunchConfigEntity();
		secondLaunchConfigEntity.setName("secondLaunchConfig");
		PackageVersionEntity secondPackageVersionEntity = new PackageVersionEntity();
		secondPackageVersionEntity.setVersionNumber("2.0.0");
		secondPackageVersionEntity.setQualifier("-SECOND");
		TargetEntity secondGroup = new TargetEntity();
		secondGroup.setType(TargetType.USER_GROUP);
		secondGroup.setName("secondGroup");

		// Save in DB
		firstPackageVersionEntity = packageVersionRepository.saveAndFlush(firstPackageVersionEntity);
		secondPackageVersionEntity = packageVersionRepository.saveAndFlush(secondPackageVersionEntity);

		firstLaunchConfigEntity = launchConfigRepository.saveAndFlush(firstLaunchConfigEntity);
		secondLaunchConfigEntity = launchConfigRepository.saveAndFlush(secondLaunchConfigEntity);

		firstGroup = targetRepository.saveAndFlush(firstGroup);
		secondGroup = targetRepository.saveAndFlush(secondGroup);

		// OverrideConfigEntities
		OverrideConfigEntity firstOverrideConfig = new OverrideConfigEntity();
		OverrideConfigEntityPK firstOverrideConfigEntityPk = new OverrideConfigEntityPK();
		firstOverrideConfigEntityPk.setLaunchConfigId(firstLaunchConfigEntity.getId());
		firstOverrideConfigEntityPk.setPackageVersionId(firstPackageVersionEntity.getId());
		firstOverrideConfigEntityPk.setTargetId(firstGroup.getId());
		firstOverrideConfig.setOverrideConfigEntityPK(firstOverrideConfigEntityPk);
		firstOverrideConfig.setLaunchConfig(firstLaunchConfigEntity);
		firstOverrideConfig.setPackageVersion(firstPackageVersionEntity);
		firstOverrideConfig.setTarget(firstGroup);

		OverrideConfigEntity secondOverrideConfig = new OverrideConfigEntity();
		OverrideConfigEntityPK secondOverrideConfigEntityPk = new OverrideConfigEntityPK();
		secondOverrideConfigEntityPk.setLaunchConfigId(secondLaunchConfigEntity.getId());
		secondOverrideConfigEntityPk.setPackageVersionId(secondPackageVersionEntity.getId());
		secondOverrideConfigEntityPk.setTargetId(secondGroup.getId());
		secondOverrideConfig.setOverrideConfigEntityPK(secondOverrideConfigEntityPk);
		secondOverrideConfig.setLaunchConfig(secondLaunchConfigEntity);
		secondOverrideConfig.setPackageVersion(secondPackageVersionEntity);
		secondOverrideConfig.setTarget(secondGroup);

		// Save in DB
		Arrays.asList(firstOverrideConfig, secondOverrideConfig).forEach(o -> overrideConfigRepository.saveAndFlush(o));
	}

	@Test
	void shouldFilterByPackageVersion() {

		// Filter on number
		OverrideConfigFilter packageVersionFilter = new OverrideConfigFilter();
		packageVersionFilter.setPackageVersion("1");
		Specification<OverrideConfigEntity> overrideConfigEntitySpecification = new OverrideConfigSpecification(
				packageVersionFilter);

		// Call service
		List<OverrideConfigEntity> overrideConfigEntities = overrideConfigRepository
			.findAll(overrideConfigEntitySpecification);

		// Test results
		assertNotNull(overrideConfigEntities);
		assertFalse(overrideConfigEntities.isEmpty());
		assertEquals(1, overrideConfigEntities.size());
		assertEquals("1.0.0", overrideConfigEntities.get(0).getPackageVersion().getVersionNumber());

		// Filter on qualifier
		packageVersionFilter = new OverrideConfigFilter();
		packageVersionFilter.setPackageVersion("D");
		overrideConfigEntitySpecification = new OverrideConfigSpecification(packageVersionFilter);

		// Call service
		overrideConfigEntities = overrideConfigRepository.findAll(overrideConfigEntitySpecification);

		// Test results
		assertNotNull(overrideConfigEntities);
		assertFalse(overrideConfigEntities.isEmpty());
		assertEquals(1, overrideConfigEntities.size());
		assertEquals("-SECOND", overrideConfigEntities.get(0).getPackageVersion().getQualifier());
	}

	@Test
	void shouldFilterByLaunchConfig() {
		// Filter on launch config
		OverrideConfigFilter launchConfigFilter = new OverrideConfigFilter();
		launchConfigFilter.setLaunchConfig("first");
		Specification<OverrideConfigEntity> overrideConfigEntitySpecification = new OverrideConfigSpecification(
				launchConfigFilter);

		// Call service
		List<OverrideConfigEntity> overrideConfigEntities = overrideConfigRepository
			.findAll(overrideConfigEntitySpecification);

		// Test results
		assertNotNull(overrideConfigEntities);
		assertFalse(overrideConfigEntities.isEmpty());
		assertEquals(1, overrideConfigEntities.size());
		assertEquals("firstLaunchConfig", overrideConfigEntities.get(0).getLaunchConfig().getName());
	}

	@Test
	void shouldFilterByGroup() {
		// Filter on group
		OverrideConfigFilter groupFilter = new OverrideConfigFilter();
		groupFilter.setGroup("second");
		Specification<OverrideConfigEntity> overrideConfigEntitySpecification = new OverrideConfigSpecification(
				groupFilter);

		// Call service
		List<OverrideConfigEntity> overrideConfigEntities = overrideConfigRepository
			.findAll(overrideConfigEntitySpecification);

		// Test results
		assertNotNull(overrideConfigEntities);
		assertFalse(overrideConfigEntities.isEmpty());
		assertEquals(1, overrideConfigEntities.size());
		assertEquals("SECONDGROUP", overrideConfigEntities.get(0).getTarget().getName());
	}

}
