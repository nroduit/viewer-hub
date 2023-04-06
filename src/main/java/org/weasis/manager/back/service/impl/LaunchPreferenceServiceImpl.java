package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.weasis.manager.back.controller.exception.ConstraintException;
import org.weasis.manager.back.controller.exception.ParameterException;
import org.weasis.manager.back.controller.exception.TechnicalException;
import org.weasis.manager.back.controller.exception.WeasisException;
import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchEntityPK;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.entity.comparator.LaunchByTargetOrderComparator;
import org.weasis.manager.back.entity.comparator.TargetOrderComparator;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.enums.WeasisLevelMessageType;
import org.weasis.manager.back.model.LaunchPreference;
import org.weasis.manager.back.model.LaunchPreferencesData;
import org.weasis.manager.back.model.PreferenceLaunch;
import org.weasis.manager.back.model.WeasisConfig;
import org.weasis.manager.back.model.weasis.WeasisMessage;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.LaunchPreferredRepository;
import org.weasis.manager.back.repository.LaunchRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.repository.specification.LaunchByTargetConfigPreferredSpecification;
import org.weasis.manager.back.service.CacheService;
import org.weasis.manager.back.service.GroupService;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.service.OverrideConfigService;
import org.weasis.manager.back.service.PackageService;
import org.weasis.manager.back.util.JsonUtil;
import org.weasis.manager.back.util.MultiValueMapUtil;
import org.weasis.manager.back.util.PackageUtil;
import org.weasis.manager.back.util.StringUtil;
import org.weasis.manager.back.util.XmlUtil;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Launch Preferences
 */
@Service
@Transactional
@Slf4j
public class LaunchPreferenceServiceImpl implements LaunchPreferenceService, Serializable {

	private static final long serialVersionUID = 6169958674513752164L;

	// Repositories
	private final LaunchRepository launchRepository;

	private final LaunchConfigRepository launchConfigRepository;

	private final LaunchPreferredRepository launchPreferredRepository;

	private final TargetRepository targetRepository;

	private final OverrideConfigService overrideConfigService;

	// Services
	private final GroupService groupService;

	private final PackageService packageService;

	private final CacheService cacheService;

	/**
	 * Autowired constructor with parameters
	 * @param launchRepository Launch Repository
	 * @param launchConfigRepository LaunchConfig Repository
	 * @param launchPreferredRepository LaunchPreferred Repository
	 * @param targetRepository Target Repository
	 */
	@Autowired
	public LaunchPreferenceServiceImpl(final LaunchRepository launchRepository,
			final LaunchConfigRepository launchConfigRepository,
			final LaunchPreferredRepository launchPreferredRepository, final TargetRepository targetRepository,
			final GroupService groupService, final PackageService packageService, final CacheService cacheService,
			final OverrideConfigService overrideConfigService) {
		this.launchRepository = launchRepository;
		this.launchConfigRepository = launchConfigRepository;
		this.launchPreferredRepository = launchPreferredRepository;
		this.targetRepository = targetRepository;
		this.groupService = groupService;
		this.packageService = packageService;
		this.cacheService = cacheService;
		this.overrideConfigService = overrideConfigService;
	}

	@Override
	public void createLaunchPreference(@Valid TargetEntity targetEntity, WeasisConfig weasisConfig,
			LaunchPreference launchPreference) {
		log.debug("createLaunchPreference");

		// Check if the target already exists
		if (!targetRepository.existsByNameIgnoreCase(targetEntity.getName())) {
			// If not existing: create the target (custom target in UI)
			targetEntity = targetRepository.save(targetEntity);
		}

		// Save a new launch in DB
		launchRepository.save(buildNewLaunch(targetEntity.getId(), weasisConfig.getId(), launchPreference.getId(),
				launchPreference.getValue()));
	}

	@Override
	public Long getLaunchPreferedId(String launchPreferedName) {
		log.debug("getLaunchPreferedId");

		// Retrieve launch prefered by name
		LaunchPreferredEntity launchPreferredEntity = launchPreferredRepository.findByName(launchPreferedName);
		return launchPreferredEntity.getId();
	}

	@Override
	public LaunchPreferencesData getLaunchPreferences(@Valid TargetEntity target, WeasisConfig selectedWeasisConfig)
			throws SQLException {
		log.debug("getLaunchPreferences");

		// Get the target corresponding to the name requested
		TargetEntity targetEntity = targetRepository.findByNameIgnoreCase(target.getName());

		if (targetEntity != null) {
			// Get the launch prefered ids
			List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.findAll();

			// Get the config corresponding to the name requested
			LaunchConfigEntity launchConfigEntity = launchConfigRepository.findById(selectedWeasisConfig.getId())
				.orElseThrow(SQLException::new);

			// Create the specification to query the launch table
			Specification<LaunchEntity> launchSpecification = new LaunchByTargetConfigPreferredSpecification(
					Collections.singletonList(targetEntity), Collections.singletonList(launchConfigEntity),
					launchPreferedEntities);

			// Apply the specification to retrieve results
			List<LaunchEntity> launchEntities = launchRepository.findAll(Specification.where(launchSpecification));

			// Transform launch entities into Launch Preferences
			List<LaunchPreference> launchPreferences = launchEntities.stream().map(p -> {
				String launchPreferedEntityName = launchPreferredRepository
					.findById(p.getLaunchEntityPK().getLaunchPreferredId())
					.map(LaunchPreferredEntity::getName)
					.orElse(null);
				return new LaunchPreference(p.getLaunchEntityPK().getLaunchPreferredId(), launchPreferedEntityName,
						p.getSelection());
			}).collect(Collectors.toList());

			return transform(target, selectedWeasisConfig, launchPreferences);
		}
		return new LaunchPreferencesData(target, selectedWeasisConfig);
	}

	@Override
	public void updateLaunchPreference(@Valid TargetEntity target, WeasisConfig weasisConfig,
			LaunchPreference launchPreference) throws SQLException {
		log.debug("updateLaunchPreference");

		// Apply the specification to retrieve results
		List<LaunchEntity> launchEntities = retrieveLaunchesByTargetNameConfigPreferedIds(target.getName(),
				weasisConfig.getId(), launchPreference.getId());

		// Set the new values
		launchEntities.forEach(l -> l.setSelection(launchPreference.getValue()));

		// Save the entities
		launchEntities.forEach(launchRepository::save);
	}

	@Override
	public void deleteLaunchPreference(@Valid TargetEntity target, WeasisConfig weasisConfig, Long launchPreferenceId)
			throws SQLException {
		log.debug("deleteLaunchPreference");

		// Apply the specification to retrieve results
		List<LaunchEntity> launchEntities = retrieveLaunchesByTargetNameConfigPreferedIds(target.getName(),
				weasisConfig.getId(), launchPreferenceId);

		// Delete the entities
		launchEntities.forEach(launchRepository::delete);
	}

	@Override
	public String retrieveLaunchValue(String targetName, String configName, String preferedName, boolean prettyPrint) {
		log.debug("retrieveLaunchValue");

		// Retrieve Launch Entity By Target/Config/Prefered names
		LaunchEntity launch = retrieveLaunchByTargetConfigPreferedNames(targetName, configName, preferedName);

		// Get the launch value
		String launchValue = launch != null ? launch.getSelection() : null;

		if (launchValue != null && prettyPrint) {
			launchValue = XmlUtil.prettyPrint(launchValue);
		}

		return launchValue;
	}

	@Override
	public MultiValueMap<String, String> buildLaunchConfiguration(MultiValueMap<String, String> launchPropertiesMap,
			String user, String host, String config, String userAgent) {
		// Retrieve Launches in DB and sort them by order of targets
		List<LaunchEntity> launchesSorted = retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets(host, user,
				config, null);

		// Filter to have only one unique prefered name
		List<LaunchEntity> launchesSortedAndFiltered =
				// filter to have only one unique prefered name
				launchesSorted.stream()
					.filter(distinctByKey(l -> l.getAssociatedPreferred().getName().toLowerCase()))
					.toList();

		// Mapping in initial launch property map
		MultiValueMap<String, String> launchProperties = mapInInitialLaunchPropertiesMap(launchPropertiesMap,
				launchesSortedAndFiltered);

		// Determine weasis package version to use
		PackageVersionEntity packageVersionToUse = determineWeasisPackageVersion(userAgent, launchProperties);

		// Determine the url which will be used to retrieve the configuration properties
		// for the
		// package version/ launch config/group of the user/host requested
		determineConfigurationPropertiesUrl(user, host, config, launchProperties, packageVersionToUse);

		return launchProperties;
	}

	/**
	 * Determine the url which will be used to retrieve the configuration properties for
	 * the package version/ launch config/group of the user/host requested
	 * @param user User
	 * @param host Host
	 * @param config Config
	 * @param launchProperties Launch properties
	 * @param packageVersionToUse Package version
	 */
	private void determineConfigurationPropertiesUrl(String user, String host, String config,
			MultiValueMap<String, String> launchProperties, PackageVersionEntity packageVersionToUse) {
		// Get the config corresponding to the name requested
		LaunchConfigEntity launchConfigEntity = launchConfigRepository.findByNameIgnoreCase(config);

		// Retrieve the groups of the host/user and sort them by priority
		List<TargetEntity> targetsToLookFor = new ArrayList<>(retrieveTargetsToLookFor(host, user).stream()
			.filter(g -> Objects.equals(g.getType(), TargetType.USER_GROUP)
					|| Objects.equals(g.getType(), TargetType.HOST_GROUP))
			.toList());
		targetsToLookFor.sort(new TargetOrderComparator());

		// Set in the variables of freemarker
		// TODO
		// launchProperties.add(PackageUtil.FREEMARKER_CONFIG_CACHE_KEY,
		// retrieveConfigToUse(packageVersionToUse, launchConfigEntity,
		// targetsToLookFor));

		retrieveOverrideConfigToUse(packageVersionToUse, launchConfigEntity, targetsToLookFor, launchProperties);
	}

	/**
	 * Retrieve the key of the configuration properties cache to use depending on the
	 * launch config and the groups of the user/host
	 * @param packageVersion Package version to evaluate
	 * @param launchConfig Launch config to evaluate
	 * @param groups Groups of the user/host
	 * @return key of the cache
	 */
	public /* String */ void retrieveOverrideConfigToUse(PackageVersionEntity packageVersion,
			LaunchConfigEntity launchConfig, List<TargetEntity> groups,
			MultiValueMap<String, String> launchProperties) {
		// String keyToReturn;

		// Corresponds to the version imported in the server without modifications by
		// configuration nor groups
		// String byDefault =
		// cacheService.constructConfigurationPropertiesKey(packageVersion.getId(), null,
		// null);

		// Package version never null otherwise should have thrown an exception before:
		// set directly the package version
		launchProperties.add(PackageUtil.FREEMARKER_PROPERTIES_PACKAGE_VERSION_ID, packageVersion.getId().toString());

		if (launchConfig == null) {
			// keyToReturn = byDefault;
			fillFreeMarkerPropertiesDefaultLaunchConfig(launchProperties);
			fillFreeMarkerPropertiesDefaultTarget(launchProperties);
		}
		else if (groups.isEmpty()) {
			// keyToReturn =
			// cacheService.constructConfigurationPropertiesKey(packageVersion.getId(),
			// launchConfig.getId(),
			// null);
			launchProperties.add(PackageUtil.FREEMARKER_PROPERTIES_LAUNCH_CONFIG_ID, launchConfig.getId().toString());
			fillFreeMarkerPropertiesDefaultTarget(launchProperties);
		}
		else {
			// keyToReturn = groups.stream()
			// .filter(group -> cacheService.getFelixWeasisConfigProperties(
			// cacheService.constructConfigurationPropertiesKey(packageVersion.getId(),
			// launchConfig.getId(), group.getId())) != null)
			// .findFirst().map(group ->
			// cacheService.constructConfigurationPropertiesKey(packageVersion.getId(),
			// launchConfig.getId(), group.getId()))
			// .orElse(byDefault);

			TargetEntity groupToUse = groups.stream()
				.filter(group -> overrideConfigService.existOverrideConfigWithVersionConfigTarget(packageVersion,
						launchConfig, group))
				.findFirst()
				.orElse(retrieveDefaultTarget());
			launchProperties.add(PackageUtil.FREEMARKER_PROPERTIES_LAUNCH_CONFIG_ID, launchConfig.getId().toString());
			launchProperties.add(PackageUtil.FREEMARKER_PROPERTIES_GROUP_ID, groupToUse.getId().toString());
		}
		// return keyToReturn;
	}

	private void fillFreeMarkerPropertiesDefaultLaunchConfig(MultiValueMap<String, String> launchProperties) {
		LaunchConfigEntity defaultLaunchConfigEntity = launchConfigRepository.findByNameIgnoreCase("default");
		if (defaultLaunchConfigEntity != null) {
			launchProperties.add(PackageUtil.FREEMARKER_PROPERTIES_LAUNCH_CONFIG_ID,
					defaultLaunchConfigEntity.getId().toString());
		}
		else {
			throw new TechnicalException("Default launch config not configured in database");
		}
	}

	private void fillFreeMarkerPropertiesDefaultTarget(MultiValueMap<String, String> launchProperties) {
		launchProperties.add(PackageUtil.FREEMARKER_PROPERTIES_GROUP_ID, retrieveDefaultTarget().getId().toString());
	}

	private TargetEntity retrieveDefaultTarget() {
		TargetEntity defaultTargetEntity = targetRepository.findByNameIgnoreCase("default");
		if (defaultTargetEntity == null) {
			throw new TechnicalException("Default target not configured in database");
		}
		return defaultTargetEntity;
	}

	@Override
	public boolean checkOnEmptyValues(LaunchEntity launchEntity) {
		return Objects.equals(launchEntity.getAssociatedPreferred().getType(), PreferredType.PROPERTY.getCode())
				|| Objects.equals(launchEntity.getAssociatedPreferred().getType(), PreferredType.ARGUMENT.getCode())
				|| !(launchEntity.getSelection().trim().isEmpty());
	}

	@Override
	public List<LaunchEntity> retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets(String host, String user,
			String configName, String preferedType) {
		// Retrieve targets to look for: current target + groups of the target
		List<TargetEntity> targetsToLookFor = retrieveTargetsToLookFor(host, user);

		// Get the config corresponding to the name requested
		LaunchConfigEntity launchConfigEntity = launchConfigRepository.findByName(configName);

		// Get the prefered corresponding to the type requested: null = all, preferedType
		// requested otherwise
		List<LaunchPreferredEntity> launchPreferedEntities = preferedType != null
				? launchPreferredRepository.findByType(preferedType) : launchPreferredRepository.findAll();

		// Create the specification to query the launch table
		Specification<LaunchEntity> launchSpecification = new LaunchByTargetConfigPreferredSpecification(
				targetsToLookFor, Collections.singletonList(launchConfigEntity), launchPreferedEntities);

		// Apply the specification to retrieve results
		List<LaunchEntity> launches = launchRepository.findAll(Specification.where(launchSpecification));

		// Fill the launches' associated entities
		fillAssociatedEntitiesLaunches(targetsToLookFor, launchPreferedEntities,
				Collections.singletonList(launchConfigEntity), launches);

		// Sort launches by targets' order in order to retrieve the highest priority group
		launches.sort(new LaunchByTargetOrderComparator());

		// Return the launches found
		return launches;
	}

	@NotNull
	private List<TargetEntity> retrieveTargetsToLookFor(String host, String user) {
		List<TargetEntity> targetsToLookFor = new ArrayList<>();

		// Find targets corresponding to the groups of the host
		if (host != null && !host.isEmpty()) {
			fillTargetsToLookFor(host, TargetType.HOST, targetsToLookFor);
		}
		// Find targets corresponding to the groups of the user
		if (user != null && !user.isEmpty()) {
			fillTargetsToLookFor(user, TargetType.USER, targetsToLookFor);
		}
		return targetsToLookFor;
	}

	@Override
	public void fillAssociatedEntitiesLaunches(@Valid List<TargetEntity> targets,
			@Valid List<LaunchPreferredEntity> launchPrefered, @Valid List<LaunchConfigEntity> launchConfigs,
			List<LaunchEntity> launches) {

		Predicate<LaunchEntity> fillAssociatedEntitiesNotValid = launch -> {

			// Targets
			Optional<TargetEntity> target = targets.stream()
				.filter(targetEntity -> Objects.equals(launch.getLaunchEntityPK().getTargetId(), targetEntity.getId()))
				.findAny();
			if (!target.isPresent()) {
				return true;
			}
			launch.setAssociatedTarget(target.get());

			// Prefered
			Optional<LaunchPreferredEntity> prefered = launchPrefered.stream()
				.filter(preferedEntity -> Objects.equals(launch.getLaunchEntityPK().getLaunchPreferredId(),
						preferedEntity.getId()))
				.findAny();
			if (!prefered.isPresent()) {
				return true;
			}
			launch.setAssociatedPreferred(prefered.get());

			// Config
			Optional<LaunchConfigEntity> config = launchConfigs.stream()
				.filter(launchConfigEntity -> Objects.equals(launch.getLaunchEntityPK().getLaunchConfigId(),
						launchConfigEntity.getId()))
				.findAny();
			if (!config.isPresent()) {
				return true;
			}
			launch.setAssociatedConfig(config.get());

			return false;
		};

		launches.removeIf(fillAssociatedEntitiesNotValid);
	}

	/**
	 * Determine version to use
	 * @param userAgent User Agent
	 * @param launchPropertiesMap Launch Properties associated to the user/host
	 */
	private PackageVersionEntity determineWeasisPackageVersion(String userAgent,
			MultiValueMap<String, String> launchPropertiesMap) {
		String version = null;
		PackageVersionEntity packageVersionEntityToReturn;

		// Retrieve version xx.xx.xx
		if (userAgent != null && userAgent.contains(StringUtil.LEFT_PARENTHESIS)) {
			String weasisVersion = userAgent.substring(0, userAgent.indexOf(StringUtil.LEFT_PARENTHESIS));
			if (weasisVersion.contains(StringUtil.SLASH)) {
				version = weasisVersion.substring(weasisVersion.indexOf(StringUtil.SLASH) + 1).trim();
			}
		}

		// // TODO: TEMP TO REMOVE only local
		version = "4.0.3";

		// Retrieve qualifier if defined in launch configuration
		String qualifier = launchPropertiesMap.get(PreferredType.QUALIFIER.getCode()) != null
				? launchPropertiesMap.get(PreferredType.QUALIFIER.getCode()).stream().findFirst().orElse(null) : null;

		// Retrieve the package version
		packageVersionEntityToReturn = packageService.retrieveAvailablePackageVersionToUse(version, qualifier);

		// Throw an exception if packageVersion not found
		if (packageVersionEntityToReturn == null) {
			throw new WeasisException(JsonUtil.serialize(new WeasisMessage("Package version",
					"Version not installed on server", WeasisLevelMessageType.WARN)));
		}

		// Set in the variables of freemarker
		launchPropertiesMap
			.add(PackageUtil.FREEMARKER_PACKAGE_VERSION, packageVersionEntityToReturn.getQualifier() == null
					? packageVersionEntityToReturn.getVersionNumber()
					: packageVersionEntityToReturn.getVersionNumber() + packageVersionEntityToReturn.getQualifier());

		return packageVersionEntityToReturn;
	}

	/**
	 * Create a new launch entity
	 * @param targetId Target id
	 * @param launchConfigId Config id
	 * @param launchPreferedId Prefered id
	 * @param launchPreferenceSelection Launch Preference selection
	 * @return Launch entity to save
	 */
	private LaunchEntity buildNewLaunch(Long targetId, Long launchConfigId, Long launchPreferedId,
			String launchPreferenceSelection) {
		LaunchEntity launchEntity = new LaunchEntity();
		LaunchEntityPK launchEntityPK = new LaunchEntityPK();
		launchEntityPK.setTargetId(targetId);
		launchEntityPK.setLaunchConfigId(launchConfigId);
		launchEntityPK.setLaunchPreferredId(launchPreferedId);
		launchEntity.setLaunchEntityPK(launchEntityPK);
		launchEntity.setSelection(launchPreferenceSelection);
		return launchEntity;
	}

	private LaunchPreferencesData transform(TargetEntity target, WeasisConfig weasisConfig,
			List<LaunchPreference> launchPreferences) {
		LaunchPreferencesData launchPreferencesData = new LaunchPreferencesData(target, weasisConfig);

		for (LaunchPreference launchPreference : launchPreferences) {

			if (launchPreference.getName().equals(LaunchPreference.LAUNCH_PREFERENCE_NAME_LAUNCH)) {
				PreferenceLaunch preferenceLaunch = PreferenceLaunch.createFromValue(launchPreference.getValue());
				launchPreferencesData.setPreferenceLaunch(preferenceLaunch);
			}
			if (launchPreference.getName().equals(LaunchPreference.LAUNCH_PREFERENCE_NAME_EXT_CONFIG)) {
				String configName = launchPreference.getValue();
				if (launchConfigRepository.existsByName(configName)) {
					Long configId = launchConfigRepository.findByName(configName).getId();
					WeasisConfig preferenceConfig = new WeasisConfig(configId, configName);
					launchPreferencesData.setPreferenceConfig(preferenceConfig);
				}
			}
			if (launchPreference.getName().equals(LaunchPreference.LAUNCH_PREFERENCE_NAME_VERSION)) {
				String preferenceVersion = launchPreference.getValue();
				launchPreferencesData.setPreferenceVersion(preferenceVersion);
			}
		}

		return launchPreferencesData;
	}

	/**
	 * Map in the initial launch properties map, the values sorted, filtered from DB
	 * @param launchPropertiesMap Initial Launch Properties Map
	 * @param launchesSortedAndFiltered Values from DB filtered and sorted
	 * @return The launchPropertiesMap with combined data
	 */
	private MultiValueMap<String, String> mapInInitialLaunchPropertiesMap(
			MultiValueMap<String, String> launchPropertiesMap, List<LaunchEntity> launchesSortedAndFiltered) {

		if (!launchesSortedAndFiltered.isEmpty()) {
			launchesSortedAndFiltered.stream()
				// filter no empty values for launch whose prefered type are not
				// property nor argument:
				// Used to avoid for example: value=
				// "http://weasis-dev.hcuge.ch/weasis-"
				// instead of value= "http://weasis-dev.hcuge.ch/weasis"
				.filter(this::checkOnEmptyValues)
				.forEach(launchEntity -> {
					if (Objects.equals(launchEntity.getAssociatedPreferred().getType(),
							PreferredType.PROPERTY.getCode())
							|| Objects.equals(launchEntity.getAssociatedPreferred().getType(),
									PreferredType.ARGUMENT.getCode())) {
						launchPropertiesMap.add(launchEntity.getAssociatedPreferred().getType(),
								launchEntity.getSelection());
					}
					else {
						MultiValueMapUtil.multiValueMapAddFirst(launchPropertiesMap,
								launchEntity.getAssociatedPreferred().getType(), launchEntity.getSelection());
					}
				});
		}
		return launchPropertiesMap;
	}

	/**
	 * Fill the ids for launches from entities
	 * @param targets Targets to compare
	 * @param launchPrefered Launch Prefered to compare
	 * @param launchConfigs Launch Configs to compare
	 * @param launches Launches to fill
	 */
	private void fillLaunchIdsFromAssociatedNames(List<TargetEntity> targets,
			List<LaunchPreferredEntity> launchPrefered, List<LaunchConfigEntity> launchConfigs,
			List<LaunchEntity> launches) {

		// Create LaunchEntityPK
		launches.forEach(l -> l.setLaunchEntityPK(new LaunchEntityPK()));

		// Targets
		launches.forEach(l -> targets.stream()
			.filter(targetEntity -> Objects.equals(l.getAssociatedTarget().getName(), targetEntity.getName()))
			.forEach(t -> l.getLaunchEntityPK().setTargetId(t.getId())));

		// Prefered
		launches.forEach(l -> launchPrefered.stream()
			.filter(preferedEntity -> Objects.equals(l.getAssociatedPreferred().getName(), preferedEntity.getName()))
			.forEach(p -> l.getLaunchEntityPK().setLaunchPreferredId(p.getId())));

		// Config
		launches.forEach(l -> launchConfigs.stream()
			.filter(launchConfigEntity -> Objects.equals(l.getAssociatedConfig().getName(),
					launchConfigEntity.getName()))
			.forEach(c -> l.getLaunchEntityPK().setLaunchConfigId(c.getId())));

	}

	/**
	 * Retrieve targets to look for (target + groups of the target) depending on the name
	 * target in parameter
	 * @param targetName Name of the target
	 * @param targetType Target Type
	 * @param targetsToLookFor List of targets to fill
	 */
	private void fillTargetsToLookFor(String targetName, TargetType targetType, List<TargetEntity> targetsToLookFor) {
		TargetEntity target = targetRepository.findByNameIgnoreCaseAndType(targetName, targetType);
		// If target exist in database
		if (target != null) {
			// Add the target to look for
			targetsToLookFor.add(target);

			List<GroupEntity> groups = groupService.retrieveGroupsByMember(target);
			if (!groups.isEmpty()) {
				List<TargetEntity> groupsTargets = groups.stream()
					.map(g -> targetRepository.findById(g.getGroupEntityPK().getGroupId()))
					.filter(Optional::isPresent)
					.map(Optional::get)
					.toList();
				// Add the groups corresponding to the target
				targetsToLookFor.addAll(groupsTargets);
			}
		}
	}

	@Override
	public List<WeasisConfig> getAllWeasisConfig() {
		log.debug("getAllWeasisConfig");
		return launchConfigRepository.findAll()
			.stream()
			.map(p -> new WeasisConfig(p.getId(), p.getName()))
			.collect(Collectors.toList());
	}

	@Override
	public <T> Predicate<T> distinctByKey(Function<? super T, ?> key) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(key.apply(t));
	}

	@Override
	public void freeMarkerModelMapping(Model model, MultiValueMap<String, String> launchPropertiesMap) {
		// Map the key/values to the freemarker model
		launchPropertiesMap.forEach((key, values) -> {
			if (Objects.equals(PreferredType.PROPERTY.getCode(), key)
					|| Objects.equals(PreferredType.ARGUMENT.getCode(), key)) {
				// replace property or argument with + by space in order for the
				// freemarker to separate name/value
				// weasis.export.dicom+false => ex: <property name="weasis.export.dicom"
				// value="false"/>
				values.replaceAll(v -> v.replace("+", " "));
				model.addAttribute(key, values.toArray());
			}
			else {
				model.addAttribute(key, values.get(0));
			}
		});
	}

	@Override
	public List<LaunchConfigEntity> createLaunchConfigs(@Valid List<LaunchConfigEntity> configs) {
		log.debug("createLaunchConfigs");

		// Save the launch config provided
		return launchConfigRepository.saveAll(configs);
	}

	@Override
	public List<LaunchPreferredEntity> createLaunchPrefered(@Valid List<LaunchPreferredEntity> launchPrefered) {
		log.debug("createLaunchPrefered");
		// Save the launch prefered provided
		return launchPreferredRepository.saveAll(launchPrefered);
	}

	@Override
	public void checkParametersLaunches(List<LaunchEntity> launches, String message) {
		if (launches.isEmpty() || launches.stream()
			.anyMatch(l -> l.getAssociatedConfig() == null || l.getAssociatedConfig().getName() == null
					|| l.getAssociatedPreferred() == null || l.getAssociatedPreferred().getName() == null
					|| l.getAssociatedTarget() == null || l.getAssociatedTarget().getName() == null)) {
			// case there is an error in the request body or empty lists
			throw new ParameterException("Launches not %s: wrong parameters".formatted(message));
		}
		else if (launches.stream()
			.anyMatch(l -> !launchConfigRepository.existsByName(l.getAssociatedConfig().getName()))) {
			// case config name does not exist in database
			throw new ParameterException("Launches not %s: one of the config does not exist".formatted(message));
		}
		else if (launches.stream()
			.anyMatch(l -> !launchPreferredRepository.existsByName(l.getAssociatedPreferred().getName()))) {
			// case prefered name does not exist in database
			throw new ParameterException("Launches not %s: one of the prefered does not exist".formatted(message));
		}
		else if (launches.stream()
			.anyMatch(l -> !targetRepository.existsByNameIgnoreCase(l.getAssociatedTarget().getName()))) {
			// case target name does not exist in database
			throw new ParameterException("Launches not %s: one of the target does not exist".formatted(message));
		}
	}

	@Override
	public List<LaunchEntity> createLaunches(List<LaunchEntity> launches) {
		log.debug("LaunchPreferenceService -> createLaunches");

		// Retrieve the entities config/prefered/target
		List<LaunchConfigEntity> launchConfigEntities = launchConfigRepository
			.findByNameIn(launches.stream().map(l -> l.getAssociatedConfig().getName()).collect(Collectors.toList()));
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.findByNameIn(
				launches.stream().map(l -> l.getAssociatedPreferred().getName()).collect(Collectors.toList()));
		List<TargetEntity> targetEntities = targetRepository
			.findByNameIn(launches.stream().map(l -> l.getAssociatedTarget().getName()).collect(Collectors.toList()));

		// Fill the primary key ids
		fillLaunchIdsFromAssociatedNames(targetEntities, launchPreferedEntities, launchConfigEntities, launches);

		// Save entities in database
		List<LaunchEntity> launchEntitiesCreated = launchRepository.saveAll(launches);

		// Fill the associated entities
		fillAssociatedEntitiesLaunches(targetEntities, launchPreferedEntities, launchConfigEntities,
				launchEntitiesCreated);

		return launchEntitiesCreated;
	}

	@Override
	public void checkParametersDeleteLaunches(List<LaunchEntity> launches) {
		// Check no issues in inputs
		checkParametersLaunches(launches, "deleted");

		// Retrieve the entities config/prefered/target
		List<LaunchConfigEntity> launchConfigEntities = launchConfigRepository
			.findByNameIn(launches.stream().map(l -> l.getAssociatedConfig().getName()).collect(Collectors.toList()));
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.findByNameIn(
				launches.stream().map(l -> l.getAssociatedPreferred().getName()).collect(Collectors.toList()));
		List<TargetEntity> targetEntities = targetRepository
			.findByNameIn(launches.stream().map(l -> l.getAssociatedTarget().getName()).collect(Collectors.toList()));
		// Fill the primary key ids
		fillLaunchIdsFromAssociatedNames(targetEntities, launchPreferedEntities, launchConfigEntities, launches);
		// Check that all launches exist
		if (!launches.stream().allMatch(l -> launchRepository.existsById(l.getLaunchEntityPK()))) {
			// Case one of the launch does not exist
			throw new ParameterException("Launches not deleted: one of the launch does not exist");
		}
	}

	@Override
	public String deleteLaunches(List<LaunchEntity> launches) {
		log.debug("deleteLaunches");

		// Delete entities in database
		launchRepository.deleteAll(launches);

		return "deleted";
	}

	@Override
	public boolean hasLaunchWithTargetName(String targetName) {
		boolean hasLaunchWithTargetName = false;

		// retrieve the target
		TargetEntity targetFound = targetRepository.findByNameIgnoreCase(targetName);

		// Check if target is associated to a launch
		if (targetFound != null) {
			hasLaunchWithTargetName = launchRepository.existsByLaunchEntityPKTargetId(targetFound.getId());
		}

		return hasLaunchWithTargetName;
	}

	@Override
	public void checkParameterDeleteLaunchConfig(String launchConfigName) {
		if (launchConfigName == null || launchConfigName.trim().isEmpty()) {
			// case there is an error in the name of the launch config: empty or not
			// filled
			throw new ParameterException("Delete not done: wrong parameters");
		}
		else if (!launchConfigRepository.existsByName(launchConfigName)) {
			// case launch config not existing
			throw new ParameterException("Delete not done: launch config not existing");
		}
		// Check launch config not associated to a launch entity
		else {
			// retrieve the launch config
			LaunchConfigEntity launchConfigFound = launchConfigRepository.findByName(launchConfigName);

			// Check if launch config is associated to a launch
			if (launchRepository.existsByLaunchEntityPKLaunchConfigId(launchConfigFound.getId())) {
				// case there is a launch associated to the launch config:
				throw new ConstraintException(
						"Delete not done: a launch is associated to the launch config. Please remove launch before deleting launch config.");
			}
		}
	}

	@Override
	public void deleteLaunchConfig(String launchConfigName) {
		log.debug("deleteLaunchConfig");

		// Retrieve the launch config
		LaunchConfigEntity launchConfig = launchConfigRepository.findByName(launchConfigName);

		// Delete launch config
		launchConfigRepository.delete(launchConfig);
	}

	@Override
	public void checkParameterDeleteLaunchPrefered(String launchPreferedName) {
		if (launchPreferedName == null || launchPreferedName.trim().isEmpty()) {
			// case there is an error in the name of the launch prefered: empty or not
			// filled
			throw new ParameterException("Delete not done: wrong parameters");
		}
		else if (!launchPreferredRepository.existsByName(launchPreferedName)) {
			// case launch prefered not existing
			throw new ParameterException("Delete not done: launch prefered not existing");
		}
		// Check launch prefered not associated to a launch entity
		else {
			// retrieve the launch prefered
			LaunchPreferredEntity launchPreferedFound = launchPreferredRepository.findByName(launchPreferedName);

			// Check if launch prefered is associated to a launch
			if (launchRepository.existsByLaunchEntityPKLaunchPreferredId(launchPreferedFound.getId())) {
				// case there is a launch associated to the launch prefered:
				throw new ConstraintException(
						"Delete not done: a launch is associated to the launch prefered. Please remove launch before deleting launch prefered.");
			}
		}
	}

	@Override
	public void deleteLaunchPrefered(String launchPreferedName) {
		log.debug("deleteLaunchPrefered");

		// Retrieve the launch prefered
		LaunchPreferredEntity launchPrefered = launchPreferredRepository.findByName(launchPreferedName);

		// Delete launch Prefered
		launchPreferredRepository.delete(launchPrefered);
	}

	@Override
	public List<LaunchEntity> retrieveGroupLaunches(@Valid TargetEntity group, String launchConfigName) {

		// Get the config corresponding to the name requested or if launch config name is
		// null retrieve all the launch configs
		List<LaunchConfigEntity> launchConfigEntities = launchConfigName == null ? launchConfigRepository.findAll()
				: Collections.singletonList(launchConfigRepository.findByName(launchConfigName));

		// Get all the Launch Prefered
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.findAll();

		// Create the specification to query the launch table
		Specification<LaunchEntity> launchSpecification = new LaunchByTargetConfigPreferredSpecification(
				Collections.singletonList(group), launchConfigEntities, launchPreferedEntities);

		// Apply the specification to retrieve results
		List<LaunchEntity> launches = launchRepository.findAll(Specification.where(launchSpecification));

		// Fill the launches' associated entities
		fillAssociatedEntitiesLaunches(Collections.singletonList(group), launchPreferedEntities, launchConfigEntities,
				launches);

		// Sort launches by targets' order
		launches.sort(new LaunchByTargetOrderComparator());

		// Return the launches found
		return launches;
	}

	@Override
	public List<LaunchPreferredEntity> retrieveLaunchPrefered(String preferedType) {
		log.debug("retrieveLaunchPrefered");
		// Retrieve all the launch prefered
		return preferedType == null ? launchPreferredRepository.findAll()
				: launchPreferredRepository.findByType(preferedType);
	}

	@Override
	public boolean existLaunchPreferedPreferedType(String preferedType) {
		log.debug("existLaunchPreferedPreferedType");
		return launchPreferredRepository.existsByType(preferedType);
	}

	@Override
	public List<LaunchConfigEntity> retrieveLaunchConfig() {
		log.debug("retrieveLaunchConfig");
		// Retrieve all the launch config
		return launchConfigRepository.findAll();
	}

	@Override
	public List<LaunchEntity> retrieveLaunchesById(@Valid TargetEntity targetEntity) {
		return launchRepository.findByLaunchEntityPKTargetId(targetEntity.getId());
	}

	@Override
	public List<LaunchConfigEntity> retrieveLaunchConfigsById(List<Long> idsLaunchConfig) {
		return launchConfigRepository.findAllById(idsLaunchConfig);
	}

	@Override
	public List<LaunchPreferredEntity> retrieveLaunchPreferedById(List<Long> idsLaunchPrefered) {
		return launchPreferredRepository.findAllById(idsLaunchPrefered);
	}

	/**
	 * Retrieve Launch By Target/Config/Prefered names
	 * @param targetName Target Name
	 * @param configName Config Name
	 * @param preferedName Prefered Name
	 * @return LaunchEntity found
	 */
	private LaunchEntity retrieveLaunchByTargetConfigPreferedNames(String targetName, String configName,
			String preferedName) {
		// Get the target corresponding to the name requested
		TargetEntity targetEntity = targetRepository.findByNameIgnoreCase(targetName);
		// Get the config corresponding to the name requested
		LaunchConfigEntity launchConfigEntity = launchConfigRepository.findByName(configName);
		// Get the prefered corresponding to the name requested
		LaunchPreferredEntity launchPreferedEntity = launchPreferredRepository.findByName(preferedName);

		// Create the specification to query the launch table
		Specification<LaunchEntity> launchSpecification = new LaunchByTargetConfigPreferredSpecification(
				Collections.singletonList(targetEntity), Collections.singletonList(launchConfigEntity),
				Collections.singletonList(launchPreferedEntity));

		// Apply the specification to retrieve results
		Optional<LaunchEntity> oLaunch = launchRepository.findOne(Specification.where(launchSpecification));

		// Return the entity found
		return oLaunch.orElse(null);
	}

	/**
	 * Retrieve Launches By Target name and Config/Prefered ids
	 * @param targetName Target Name
	 * @param configId Config Id
	 * @param preferedId Prefered Id
	 * @return LaunchEntities found
	 * @throws SQLException In case of issues with the repositories
	 */
	private List<LaunchEntity> retrieveLaunchesByTargetNameConfigPreferedIds(String targetName, Long configId,
			Long preferedId) throws SQLException {
		// Get the target corresponding to the name requested
		TargetEntity targetEntity = targetRepository.findByNameIgnoreCase(targetName);
		// Get the config corresponding to the name requested
		LaunchConfigEntity launchConfigEntity = launchConfigRepository.findById(configId)
			.orElseThrow(SQLException::new);
		// Get the launch prefered ids
		LaunchPreferredEntity launchPreferedEntity = launchPreferredRepository.findById(preferedId)
			.orElseThrow(SQLException::new);

		// Create the specification to query the launch table
		Specification<LaunchEntity> launchSpecification = new LaunchByTargetConfigPreferredSpecification(
				Collections.singletonList(targetEntity), Collections.singletonList(launchConfigEntity),
				Collections.singletonList(launchPreferedEntity));

		// Apply the specification to retrieve results
		return launchRepository.findAll(Specification.where(launchSpecification));
	}

}
