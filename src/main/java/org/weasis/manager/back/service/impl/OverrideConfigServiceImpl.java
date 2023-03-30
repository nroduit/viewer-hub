package org.weasis.manager.back.service.impl;

import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntity;
import org.weasis.manager.back.entity.OverrideConfigEntityPK;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.repository.OverrideConfigRepository;
import org.weasis.manager.back.service.OverrideConfigService;

@Service
public class OverrideConfigServiceImpl implements OverrideConfigService {

	// Repositories
	private final OverrideConfigRepository overrideConfigRepository;

	@Autowired
	public OverrideConfigServiceImpl(final OverrideConfigRepository overrideConfigRepository) {
		this.overrideConfigRepository = overrideConfigRepository;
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

}
