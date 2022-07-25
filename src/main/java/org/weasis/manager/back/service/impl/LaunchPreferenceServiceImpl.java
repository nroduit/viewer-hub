package org.weasis.manager.back.service.impl;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.Instant;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.weasis.manager.back.entity.GroupEntity;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchEntityPK;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.entity.comparator.LaunchByTargetOrderComparator;
import org.weasis.manager.back.enums.PreferredType;
import org.weasis.manager.back.enums.TargetType;
import org.weasis.manager.back.model.ErrorMessage;
import org.weasis.manager.back.model.LaunchPreference;
import org.weasis.manager.back.model.LaunchPreferencesData;
import org.weasis.manager.back.model.PreferenceLaunch;
import org.weasis.manager.back.model.WeasisConfig;
import org.weasis.manager.back.repository.LaunchConfigRepository;
import org.weasis.manager.back.repository.LaunchPreferredRepository;
import org.weasis.manager.back.repository.LaunchRepository;
import org.weasis.manager.back.repository.TargetRepository;
import org.weasis.manager.back.repository.specification.LaunchByTargetConfigPreferredSpecification;
import org.weasis.manager.back.service.GroupService;
import org.weasis.manager.back.service.LaunchPreferenceService;
import org.weasis.manager.back.util.MDCUtil;
import org.weasis.manager.back.util.MultiValueMapUtil;
import org.weasis.manager.back.util.XmlUtil;

/**
 * CRUD (Create, Read, Update and Delete) methods for Weasis Launch Preferences
 */
@Service
@Transactional
public class LaunchPreferenceServiceImpl implements LaunchPreferenceService, Serializable {

	private static final long serialVersionUID = 6169958674513752164L;

	private static final Logger LOGGER = LoggerFactory.getLogger(LaunchPreferenceServiceImpl.class);

	// Repositories
	private final LaunchRepository launchRepository;

	private final LaunchConfigRepository launchConfigRepository;

	private final LaunchPreferredRepository launchPreferredRepository;

	private final TargetRepository targetRepository;

	// Services
	private final GroupService groupService;

	/**
	 * Autowired constructor with parameters
	 * @param launchRepository Launch Repository
	 * @param launchConfigRepository LaunchConfig Repository
	 * @param launchPreferredRepository LaunchPreferred Repository
	 * @param targetRepository Target Repository
	 */
	@Autowired
	public LaunchPreferenceServiceImpl(LaunchRepository launchRepository, LaunchConfigRepository launchConfigRepository,
			LaunchPreferredRepository launchPreferredRepository, TargetRepository targetRepository,
			GroupService groupService) {
		this.launchRepository = launchRepository;
		this.launchConfigRepository = launchConfigRepository;
		this.launchPreferredRepository = launchPreferredRepository;
		this.targetRepository = targetRepository;
		this.groupService = groupService;
	}

	/**
	 * Save a new launch preference
	 * @param targetEntity Target
	 * @param weasisConfig Config
	 * @param launchPreference Launch Preference
	 */
	@Override
	public void createLaunchPreference(TargetEntity targetEntity, WeasisConfig weasisConfig,
			LaunchPreference launchPreference) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("createLaunchPreference", targetEntity.getName(), weasisConfig.getName(),
				launchPreference.getName(), launchPreference.getValue());

		// Check if the target already exists
		if (!targetRepository.existsByNameIgnoreCase(targetEntity.getName())) {
			// If not existing: create the target (custom target in UI)
			targetEntity = targetRepository.save(targetEntity);
		}

		// Save a new launch in DB
		launchRepository.save(buildNewLaunch(targetEntity.getId(), weasisConfig.getId(), launchPreference.getId(),
				launchPreference.getValue()));

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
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

	/**
	 * Retrieve the id of a Launch Prefered
	 * @param launchPreferedName Launch Prefered name to retrieve
	 * @return Id of the launch prefered entity found
	 */
	@Override
	public Long getLaunchPreferedId(String launchPreferedName) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("getLaunchPreferedId", launchPreferedName);

		// Retrieve launch prefered by name
		LaunchPreferredEntity launchPreferredEntity = launchPreferredRepository.findByName(launchPreferedName);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return launchPreferredEntity.getId();
	}

	/**
	 * Returns the list of all Launch Preferences found for a User/Host and a Weasis
	 * Config (name)
	 * @param target Target
	 * @param selectedWeasisConfig Weasis Config
	 * @return the list of all Launch Preferences found for a User/Host and a Weasis
	 * Config (name)
	 * @throws SQLException In case of issues with the repositories
	 */
	@Override
	public LaunchPreferencesData getLaunchPreferences(TargetEntity target, WeasisConfig selectedWeasisConfig)
			throws SQLException {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("getLaunchPreferences", target.getName(),
				selectedWeasisConfig.getId().toString());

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
						.findById(p.getLaunchEntityPK().getLaunchPreferredId()).map(LaunchPreferredEntity::getName)
						.orElse(null);
				return new LaunchPreference(p.getLaunchEntityPK().getLaunchPreferredId(), launchPreferedEntityName,
						p.getSelection());
			}).collect(Collectors.toList());

			MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
			return transform(target, selectedWeasisConfig, launchPreferences);
		}
		return new LaunchPreferencesData(target, selectedWeasisConfig);
	}

	/**
	 * Update the launch preference in parameter
	 * @param target Target
	 * @param weasisConfig Config
	 * @param launchPreference Launch Preference
	 */
	@Override
	public void updateLaunchPreference(TargetEntity target, WeasisConfig weasisConfig,
			LaunchPreference launchPreference) throws SQLException {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("updateLaunchPreference", target.getName(), weasisConfig.getName(),
				launchPreference.getName(), launchPreference.getValue());

		// Apply the specification to retrieve results
		List<LaunchEntity> launchEntities = retrieveLaunchesByTargetNameConfigPreferedIds(target.getName(),
				weasisConfig.getId(), launchPreference.getId());

		// Set the new values
		launchEntities.forEach(l -> l.setSelection(launchPreference.getValue()));

		// Save the entities
		launchEntities.forEach(launchRepository::save);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
	}

	/**
	 * Delete a launch preference
	 * @param target Target
	 * @param weasisConfig Weasis Config
	 * @param launchPreferenceId Launch Preference
	 */
	@Override
	public void deleteLaunchPreference(TargetEntity target, WeasisConfig weasisConfig, Long launchPreferenceId)
			throws SQLException {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("deleteLaunchPreference", target.getName(), weasisConfig.getName(),
				launchPreferenceId.toString());

		// Apply the specification to retrieve results
		List<LaunchEntity> launchEntities = retrieveLaunchesByTargetNameConfigPreferedIds(target.getName(),
				weasisConfig.getId(), launchPreferenceId);

		// Delete the entities
		launchEntities.forEach(launchRepository::delete);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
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
	 * Retrieve the launch value depending on target name, config name, prefered name
	 * @param targetName Target Name
	 * @param configName Config Name
	 * @param preferedName Prefered Name
	 * @param prettyPrint Pretty Print flag
	 * @return the launch value depending on target name, config name, prefered name
	 */
	@Override
	public String retrieveLaunchValue(String targetName, String configName, String preferedName, boolean prettyPrint) {
		Instant tStart = Instant.now();

		MDCUtil.startDBOperationLogging("retrieveLaunchValue", targetName, configName, preferedName);

		// Retrieve Launch Entity By Target/Config/Prefered names
		LaunchEntity launch = retrieveLaunchByTargetConfigPreferedNames(targetName, configName, preferedName);

		// Get the launch value
		String launchValue = launch != null ? launch.getSelection() : null;

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		if (launchValue != null && prettyPrint) {
			launchValue = XmlUtil.prettyPrint(launchValue);
		}

		return launchValue;
	}

	/**
	 * Build Launch Configuration
	 * @param launchPropertiesMap Initial launch map to fill
	 * @param user User
	 * @param host Host
	 * @param config Configuration selected
	 * @return MultiValueMap<String, String> corresponding to the map filled with DB
	 * values(sorted and filtered)
	 */
	@Override
	public MultiValueMap<String, String> buildLaunchConfiguration(MultiValueMap<String, String> launchPropertiesMap,
			String user, String host, String config) {
		// Retrieve Launches in DB and sort them by order of targets
		List<LaunchEntity> launchesSorted = retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets(host, user,
				config, null);

		// Filter to have only one unique prefered name
		List<LaunchEntity> launchesSortedAndFiltered =
				// filter to have only one unique prefered name
				launchesSorted.stream().filter(distinctByKey(l -> l.getAssociatedPreferred().getName().toLowerCase()))
						.collect(Collectors.toList());

		// Mapping in initial launch property map
		return mapInInitialLaunchPropertiesMap(launchPropertiesMap, launchesSortedAndFiltered);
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
					.filter(this::checkOnEmptyValues).forEach(launchEntity -> {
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
	 * Filter empty values for Prefered not argument nor property
	 * @param launchEntity Launch Entity to evaluate
	 * @return false if empty value for launch not argument nor property, true otherwise
	 */
	@Override
	public boolean checkOnEmptyValues(LaunchEntity launchEntity) {
		return Objects.equals(launchEntity.getAssociatedPreferred().getType(), PreferredType.PROPERTY.getCode())
				|| Objects.equals(launchEntity.getAssociatedPreferred().getType(), PreferredType.ARGUMENT.getCode())
				|| !(launchEntity.getSelection().trim().isEmpty());
	}

	/**
	 * Retrieve launches by host/user/config/preferedType ordered by Targets
	 * @param host Host
	 * @param user User
	 * @param configName Config name
	 * @param preferedType Prefered type: if null => all prefered type, specific prefered
	 * type otherwise
	 * @return List of launch entities ordered
	 */
	@Override
	public List<LaunchEntity> retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets(String host, String user,
			String configName, String preferedType) {
		List<TargetEntity> targetsToLookFor = new ArrayList<>();

		// Find targets corresponding to the groups of the host
		if (host != null && !host.isEmpty()) {
			fillTargetsToLookFor(host, TargetType.HOST, targetsToLookFor);
		}
		// Find targets corresponding to the groups of the user
		if (user != null && !user.isEmpty()) {
			fillTargetsToLookFor(user, TargetType.USER, targetsToLookFor);
		}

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

		// Sort launches by targets' order
		launches.sort(new LaunchByTargetOrderComparator());

		// Return the launches found
		return launches;
	}

	/**
	 * Fill the launches' associated entities
	 * @param targets Targets to fill
	 * @param launchPrefered Launch Prefered to fill
	 * @param launchConfigs Launch Configs to fill
	 * @param launches Launches filled
	 */
	@Override
	public void fillAssociatedEntitiesLaunches(List<TargetEntity> targets, List<LaunchPreferredEntity> launchPrefered,
			List<LaunchConfigEntity> launchConfigs, List<LaunchEntity> launches) {

		Predicate<LaunchEntity> fillAssociatedEntitiesNotValid = launch -> {

			// Targets
			Optional<TargetEntity> target = targets.stream().filter(
					targetEntity -> Objects.equals(launch.getLaunchEntityPK().getTargetId(), targetEntity.getId()))
					.findAny();
			if (!target.isPresent())
				return true;
			launch.setAssociatedTarget(target.get());

			// Prefered
			Optional<LaunchPreferredEntity> prefered = launchPrefered.stream().filter(preferedEntity -> Objects
					.equals(launch.getLaunchEntityPK().getLaunchPreferredId(), preferedEntity.getId())).findAny();
			if (!prefered.isPresent())
				return true;
			launch.setAssociatedPreferred(prefered.get());

			// Config
			Optional<LaunchConfigEntity> config = launchConfigs
					.stream().filter(launchConfigEntity -> Objects
							.equals(launch.getLaunchEntityPK().getLaunchConfigId(), launchConfigEntity.getId()))
					.findAny();
			if (!config.isPresent())
				return true;
			launch.setAssociatedConfig(config.get());

			return false;
		};

		launches.removeIf(fillAssociatedEntitiesNotValid);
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
		launches.forEach(l -> launchPrefered.stream().filter(
				preferedEntity -> Objects.equals(l.getAssociatedPreferred().getName(), preferedEntity.getName()))
				.forEach(p -> l.getLaunchEntityPK().setLaunchPreferredId(p.getId())));

		// Config
		launches.forEach(l -> launchConfigs.stream().filter(
				launchConfigEntity -> Objects.equals(l.getAssociatedConfig().getName(), launchConfigEntity.getName()))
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
						.filter(Optional::isPresent).map(Optional::get).collect(Collectors.toList());
				// Add the groups corresponding to the target
				targetsToLookFor.addAll(groupsTargets);
			}
		}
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

	/**
	 * Get all config from DB and convert them into WeasisConfig object
	 * @return a List of WeasisConfig
	 */
	@Override
	public List<WeasisConfig> getAllWeasisConfig() {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("getAllWeasisConfig");
		List<WeasisConfig> weasisConfigs = launchConfigRepository.findAll().stream()
				.map(p -> new WeasisConfig(p.getId(), p.getName())).collect(Collectors.toList());
		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return weasisConfigs;
	}

	/**
	 * Used to keep only one Object depending on the first distinct key in parameter of a
	 * List of objects
	 * @param key Key
	 * @return Predicate which allow to filter the list
	 */
	@Override
	public <T> Predicate<T> distinctByKey(Function<? super T, ?> key) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(key.apply(t));
	}

	/**
	 * Map the key/values to the freemarker model
	 * @param model Model to map
	 * @param launchPropertiesMap Key/Values to add to the model
	 */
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

	/**
	 * Save the launch config provided and return the created launch configs
	 * @param configs Launch Config to create
	 * @return Created launch config
	 */
	@Override
	public List<LaunchConfigEntity> createLaunchConfigs(List<LaunchConfigEntity> configs) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> createLaunchConfigs");

		// Save the launch config provided
		List<LaunchConfigEntity> launchConfigEntities = launchConfigRepository.saveAll(configs);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return launchConfigEntities;
	}

	/**
	 * Save the launch prefered provided and return the created launch prefered
	 * @param launchPrefered Launch Prefered to create
	 * @return Created launch prefered
	 */
	@Override
	public List<LaunchPreferredEntity> createLaunchPrefered(List<LaunchPreferredEntity> launchPrefered) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> createLaunchPrefered");

		// Save the launch prefered provided
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.saveAll(launchPrefered);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return launchPreferedEntities;
	}

	/**
	 * Check potential errors in the input of the request for launches - Check right
	 * deserialization - Check all names filled - Check config exists - Check prefered
	 * exists - Check target exists
	 * @param launches Launches to check
	 * @param tStart Logger time
	 * @return if errors return response error message, null otherwise
	 */
	@Override
	public ResponseEntity<Object> checkParametersLaunches(List<LaunchEntity> launches, Instant tStart, String message) {
		ResponseEntity<Object> response = null;

		if (launches.isEmpty() || launches.stream()
				.anyMatch(l -> l.getAssociatedConfig() == null || l.getAssociatedConfig().getName() == null
						|| l.getAssociatedPreferred() == null || l.getAssociatedPreferred().getName() == null
						|| l.getAssociatedTarget() == null || l.getAssociatedTarget().getName() == null)) {
			// case there is an error in the request body or empty lists
			response = ResponseEntity.badRequest()
					.body(new ErrorMessage(String.format("Launches not %s: wrong parameters", message)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (launches.stream()
				.anyMatch(l -> !launchConfigRepository.existsByName(l.getAssociatedConfig().getName()))) {
			// case config name does not exist in database
			response = ResponseEntity.badRequest().body(
					new ErrorMessage(String.format("Launches not %s: one of the config does not exist", message)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (launches.stream()
				.anyMatch(l -> !launchPreferredRepository.existsByName(l.getAssociatedPreferred().getName()))) {
			// case prefered name does not exist in database
			response = ResponseEntity.badRequest().body(
					new ErrorMessage(String.format("Launches not %s: one of the prefered does not exist", message)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (launches.stream()
				.anyMatch(l -> !targetRepository.existsByNameIgnoreCase(l.getAssociatedTarget().getName()))) {
			// case target name does not exist in database
			response = ResponseEntity.badRequest().body(
					new ErrorMessage(String.format("Launches not %s: one of the target does not exist", message)));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		return response;
	}

	/**
	 * Create launches in database from Jackson deserialization inputs
	 * @param launches Deserialized jackson input
	 * @return Create launches
	 */
	@Override
	public List<LaunchEntity> createLaunches(List<LaunchEntity> launches) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> createLaunches");

		// Retrieve the entities config/prefered/target
		List<LaunchConfigEntity> launchConfigEntities = launchConfigRepository.findByNameIn(
				launches.stream().map(l -> l.getAssociatedConfig().getName()).collect(Collectors.toList()));
		List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.findByNameIn(
				launches.stream().map(l -> l.getAssociatedPreferred().getName()).collect(Collectors.toList()));
		List<TargetEntity> targetEntities = targetRepository.findByNameIn(
				launches.stream().map(l -> l.getAssociatedTarget().getName()).collect(Collectors.toList()));

		// Fill the primary key ids
		fillLaunchIdsFromAssociatedNames(targetEntities, launchPreferedEntities, launchConfigEntities, launches);

		// Save entities in database
		List<LaunchEntity> launchEntitiesCreated = launchRepository.saveAll(launches);

		// Fill the associated entities
		fillAssociatedEntitiesLaunches(targetEntities, launchPreferedEntities, launchConfigEntities,
				launchEntitiesCreated);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		return launchEntitiesCreated;
	}

	/**
	 * Check potential errors in the input of the request for delete launches
	 * @param launches Launches to check
	 * @param tStart Logger time
	 * @return if errors return response error message, null otherwise
	 */
	@Override
	public ResponseEntity<Object> checkParametersDeleteLaunches(List<LaunchEntity> launches, Instant tStart) {
		// Check no issues in inputs
		ResponseEntity<Object> response = checkParametersLaunches(launches, tStart, "deleted");

		if (response == null) {
			// Retrieve the entities config/prefered/target
			List<LaunchConfigEntity> launchConfigEntities = launchConfigRepository.findByNameIn(
					launches.stream().map(l -> l.getAssociatedConfig().getName()).collect(Collectors.toList()));
			List<LaunchPreferredEntity> launchPreferedEntities = launchPreferredRepository.findByNameIn(
					launches.stream().map(l -> l.getAssociatedPreferred().getName()).collect(Collectors.toList()));
			List<TargetEntity> targetEntities = targetRepository.findByNameIn(
					launches.stream().map(l -> l.getAssociatedTarget().getName()).collect(Collectors.toList()));

			// Fill the primary key ids
			fillLaunchIdsFromAssociatedNames(targetEntities, launchPreferedEntities, launchConfigEntities, launches);

			// Check that all launches exist
			if (!launches.stream().allMatch(l -> launchRepository.existsById(l.getLaunchEntityPK()))) {
				// Case one of the launch does not exist
				response = ResponseEntity.badRequest()
						.body(new ErrorMessage("Launches not deleted: one of the launch does not exist"));
				MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
			}
		}

		return response;
	}

	/**
	 * Delete launches
	 * @param launches Launches to delete
	 * @return deleted if ok
	 */
	@Override
	public String deleteLaunches(List<LaunchEntity> launches) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> deleteLaunches");

		// Delete entities in database
		launchRepository.deleteAll(launches);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		return "deleted";
	}

	/**
	 * Check if a launch is associated to the target in parameter
	 * @param targetName Target Name
	 * @return true if a launch is associated to the target
	 */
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

	/**
	 * Check parameter for delete launch config - check name not empty - check selected
	 * launch config exist - check there is no launch associated to this launch config
	 * @param launchConfigName Launch Config name to check
	 * @param tStart Logger time
	 * @return if ok null, error message otherwise
	 */
	@Override
	public ResponseEntity<Object> checkParameterDeleteLaunchConfig(String launchConfigName, Instant tStart) {
		ResponseEntity<Object> response = null;
		if (launchConfigName == null || launchConfigName.trim().isEmpty()) {
			// case there is an error in the name of the launch config: empty or not
			// filled
			response = ResponseEntity.badRequest().body(new ErrorMessage("Delete not done: wrong parameters"));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (!launchConfigRepository.existsByName(launchConfigName)) {
			// case launch config not existing
			response = ResponseEntity.badRequest()
					.body(new ErrorMessage("Delete not done: launch config not existing"));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		// Check launch config not associated to a launch entity
		else {
			// retrieve the launch config
			LaunchConfigEntity launchConfigFound = launchConfigRepository.findByName(launchConfigName);

			// Check if launch config is associated to a launch
			if (launchRepository.existsByLaunchEntityPKLaunchConfigId(launchConfigFound.getId())) {
				// case there is a launch associated to the launch config:
				response = ResponseEntity.badRequest().body(new ErrorMessage(
						"Delete not done: a launch is associated to the launch config. Please remove launch before deleting launch config."));
				MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
			}
		}

		return response;
	}

	/**
	 * Delete launch config for the name in parameter
	 * @param launchConfigName Launch Config name
	 */
	@Override
	public void deleteLaunchConfig(String launchConfigName) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> deleteLaunchConfig");

		// Retrieve the launch config
		LaunchConfigEntity launchConfig = launchConfigRepository.findByName(launchConfigName);

		// Delete launch config
		launchConfigRepository.delete(launchConfig);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
	}

	/**
	 * Check parameter for delete launch prefered - check name not empty - check selected
	 * launch prefered exist - check there is no launch associated to this launch prefered
	 * @param launchPreferedName Launch Prefered name to check
	 * @param tStart Logger time
	 * @return if ok null, error message otherwise
	 */
	@Override
	public ResponseEntity<Object> checkParameterDeleteLaunchPrefered(String launchPreferedName, Instant tStart) {
		ResponseEntity<Object> response = null;
		if (launchPreferedName == null || launchPreferedName.trim().isEmpty()) {
			// case there is an error in the name of the launch prefered: empty or not
			// filled
			response = ResponseEntity.badRequest().body(new ErrorMessage("Delete not done: wrong parameters"));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		else if (!launchPreferredRepository.existsByName(launchPreferedName)) {
			// case launch prefered not existing
			response = ResponseEntity.badRequest()
					.body(new ErrorMessage("Delete not done: launch prefered not existing"));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}
		// Check launch prefered not associated to a launch entity
		else {
			// retrieve the launch prefered
			LaunchPreferredEntity launchPreferedFound = launchPreferredRepository.findByName(launchPreferedName);

			// Check if launch prefered is associated to a launch
			if (launchRepository.existsByLaunchEntityPKLaunchPreferredId(launchPreferedFound.getId()))
				// case there is a launch associated to the launch prefered:
				response = ResponseEntity.badRequest().body(new ErrorMessage(
						"Delete not done: a launch is associated to the launch prefered. Please remove launch before deleting launch prefered."));
			MDCUtil.endWSLogging(tStart, false, LOGGER, null, null);
		}

		return response;
	}

	/**
	 * Delete launch prefered for the name in parameter
	 * @param launchPreferedName Launch Prefered name
	 */
	@Override
	public void deleteLaunchPrefered(String launchPreferedName) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> deleteLaunchPrefered");

		// Retrieve the launch prefered
		LaunchPreferredEntity launchPrefered = launchPreferredRepository.findByName(launchPreferedName);

		// Delete launch Prefered
		launchPreferredRepository.delete(launchPrefered);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
	}

	/**
	 * Retrieve launches for the group in parameter
	 * @param group Group
	 * @param launchConfigName Launch Config Name
	 * @return Launches found
	 */
	@Override
	public List<LaunchEntity> retrieveGroupLaunches(TargetEntity group, String launchConfigName) {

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

	/**
	 * Retrieve launch prefered depending on prefered type (if null retrieve all the
	 * launch prefered)
	 * @param preferedType Prefered type
	 * @return launch prefered found
	 */
	@Override
	public List<LaunchPreferredEntity> retrieveLaunchPrefered(String preferedType) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> retrieveLaunchPrefered");

		// Retrieve all the launch prefered
		List<LaunchPreferredEntity> launchPreferedEntities = preferedType == null ? launchPreferredRepository.findAll()
				: launchPreferredRepository.findByType(preferedType);

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		return launchPreferedEntities;
	}

	/**
	 * Check if the prefered type exists in the launch prefered table
	 * @param preferedType Prefered type to look for
	 * @return true if the prefered type exists in the launch prefered table
	 */
	@Override
	public boolean existLaunchPreferedPreferedType(String preferedType) {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> existLaunchPreferedPreferedType");
		boolean exist = launchPreferredRepository.existsByType(preferedType);
		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);
		return exist;
	}

	/**
	 * Retrieve all launch config
	 * @return launch config found
	 */
	@Override
	public List<LaunchConfigEntity> retrieveLaunchConfig() {
		Instant tStart = Instant.now();
		MDCUtil.startDBOperationLogging("LaunchPreferenceService -> retrieveLaunchConfig");

		// Retrieve all the launch config
		List<LaunchConfigEntity> launchConfigEntities = launchConfigRepository.findAll();

		MDCUtil.endDBOperationLogging(tStart, true, LOGGER, null);

		return launchConfigEntities;
	}

	/**
	 * Retrieve launches by target id
	 * @param targetEntity Target to look for
	 * @return Launches found
	 */
	@Override
	public List<LaunchEntity> retrieveLaunchesById(TargetEntity targetEntity) {
		return launchRepository.findByLaunchEntityPKTargetId(targetEntity.getId());
	}

	/**
	 * Retrieve LaunchConfigs By Id
	 * @param idsLaunchConfig Ids to look for
	 * @return entities found
	 */
	@Override
	public List<LaunchConfigEntity> retrieveLaunchConfigsById(List<Long> idsLaunchConfig) {
		return launchConfigRepository.findAllById(idsLaunchConfig);
	}

	/**
	 * Retrieve LaunchPrefered By Id
	 * @param idsLaunchPrefered Ids to look for
	 * @return entities found
	 */
	@Override
	public List<LaunchPreferredEntity> retrieveLaunchPreferedById(List<Long> idsLaunchPrefered) {
		return launchPreferredRepository.findAllById(idsLaunchPrefered);
	}

}
