package org.weasis.manager.back.service.impl;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntityPK;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.repository.OverrideConfigRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.service.OverrideConfigService;

@Service
public class OverrideConfigServiceImpl implements OverrideConfigService {

	// Repositories
	private final OverrideConfigRepository overrideConfigRepository;

	private final TargetRepository targetRepository;

	@Autowired
	public OverrideConfigServiceImpl(final OverrideConfigRepository overrideConfigRepository,
			final TargetRepository targetRepository) {
		this.overrideConfigRepository = overrideConfigRepository;
		this.targetRepository = targetRepository;
	}

	@Override
	public OverrideConfigEntity create(OverrideConfigEntity overrideConfig) {
		return overrideConfigRepository.save(overrideConfig);
	}

	@Override
	public OverrideConfigEntity update(OverrideConfigEntity overrideConfig) {
		OverrideConfigEntityPK overrideConfigEntityPK = new OverrideConfigEntityPK();
		overrideConfigEntityPK.setPackageVersionId(overrideConfig.getPackageVersion().getId());
		overrideConfigEntityPK.setLaunchConfigId(overrideConfig.getLaunchConfig().getId());
		overrideConfigEntityPK.setTargetId(overrideConfig.getTarget().getId());
		overrideConfig.setOverrideConfigEntityPK(overrideConfigEntityPK);
		return overrideConfigRepository.save(overrideConfig);
	}

	@Override
	public OverrideConfigEntity retrieveProperties(Long packageVersionId, Long launchConfigId, Long groupId) {
		return overrideConfigRepository.findByPackageVersionIdAndLaunchConfigIdAndTargetId(packageVersionId,
				launchConfigId, groupId);
	}

	@Override
	public boolean existOverrideConfigWithVersionConfigTarget(PackageVersionEntity packageVersion,
			LaunchConfigEntity launchConfig, TargetEntity target) {
		return overrideConfigRepository.existsByPackageVersionIdAndLaunchConfigIdAndTargetId(packageVersion.getId(),
				launchConfig.getId(), target.getId());
	}

	@Override
	public void saveAll(Set<OverrideConfigEntity> overrideConfigEntities) {
		overrideConfigRepository.saveAll(overrideConfigEntities);
	}

	@Override
	public Set<PackageVersionEntity> retrieveDistinctPackageVersionEntities() {
		return overrideConfigRepository.findAll()
			.stream()
			.map(OverrideConfigEntity::getPackageVersion)
			.collect(Collectors.toSet());
	}

	@Override
	public Set<LaunchConfigEntity> retrieveDistinctLaunchConfigEntities() {
		return overrideConfigRepository.findAll()
			.stream()
			.map(OverrideConfigEntity::getLaunchConfig)
			.collect(Collectors.toSet());
	}

	@Override
	public Set<TargetEntity> retrieveDistinctGroupEntities() {
		return targetRepository.findAll()
			.stream()
			.filter(t -> Objects.equals(t.getType(), TargetType.HOST_GROUP)
					|| Objects.equals(t.getType(), TargetType.USER_GROUP)
					|| Objects.equals(t.getType(), TargetType.DEFAULT))
			.collect(Collectors.toSet());
	}

}
