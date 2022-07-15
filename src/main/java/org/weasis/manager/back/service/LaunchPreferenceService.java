package org.weasis.manager.back.service;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.weasis.manager.back.entity.LaunchConfigEntity;
import org.weasis.manager.back.entity.LaunchEntity;
import org.weasis.manager.back.entity.LaunchPreferredEntity;
import org.weasis.manager.back.entity.TargetEntity;
import org.weasis.manager.back.model.LaunchPreference;
import org.weasis.manager.back.model.LaunchPreferencesData;
import org.weasis.manager.back.model.WeasisConfig;

public interface LaunchPreferenceService {

	void createLaunchPreference(TargetEntity targetEntity, WeasisConfig weasisConfig,
			LaunchPreference launchPreference);

	Long getLaunchPreferedId(String launchPreferedName);

	LaunchPreferencesData getLaunchPreferences(TargetEntity target, WeasisConfig selectedWeasisConfig)
			throws SQLException;

	void updateLaunchPreference(TargetEntity target, WeasisConfig weasisConfig, LaunchPreference launchPreference)
			throws SQLException;

	void deleteLaunchPreference(TargetEntity target, WeasisConfig weasisConfig, Long launchPreferenceId)
			throws SQLException;

	String retrieveLaunchValue(String targetName, String configName, String preferedName, boolean prettyPrint);

	MultiValueMap<String, String> buildLaunchConfiguration(MultiValueMap<String, String> launchPropertiesMap,
			String user, String host, String config);

	boolean checkOnEmptyValues(LaunchEntity launchEntity);

	List<LaunchEntity> retrieveLaunchesByHostUserConfigPreferedTypeOrderByTargets(String host, String user,
			String configName, String preferedType);

	void fillAssociatedEntitiesLaunches(List<TargetEntity> targets, List<LaunchPreferredEntity> launchPrefered,
			List<LaunchConfigEntity> launchConfigs, List<LaunchEntity> launches);

	List<WeasisConfig> getAllWeasisConfig();

	<T> Predicate<T> distinctByKey(Function<? super T, ?> key);

	void freeMarkerModelMapping(Model model, MultiValueMap<String, String> launchPropertiesMap);

	List<LaunchConfigEntity> createLaunchConfigs(List<LaunchConfigEntity> configs);

	List<LaunchPreferredEntity> createLaunchPrefered(List<LaunchPreferredEntity> launchPrefered);

	ResponseEntity<Object> checkParametersLaunches(List<LaunchEntity> launches, Instant tStart, String message);

	List<LaunchEntity> createLaunches(List<LaunchEntity> launches);

	ResponseEntity<Object> checkParametersDeleteLaunches(List<LaunchEntity> launches, Instant tStart);

	String deleteLaunches(List<LaunchEntity> launches);

	boolean hasLaunchWithTargetName(String targetName);

	ResponseEntity<Object> checkParameterDeleteLaunchConfig(String launchConfigName, Instant tStart);

	void deleteLaunchConfig(String launchConfigName);

	ResponseEntity<Object> checkParameterDeleteLaunchPrefered(String launchPreferedName, Instant tStart);

	void deleteLaunchPrefered(String launchPreferedName);

	List<LaunchEntity> retrieveGroupLaunches(TargetEntity group, String launchConfigName);

	List<LaunchPreferredEntity> retrieveLaunchPrefered(String preferedType);

	boolean existLaunchPreferedPreferedType(String preferedType);

	List<LaunchConfigEntity> retrieveLaunchConfig();

	List<LaunchEntity> retrieveLaunchesById(TargetEntity targetEntity);

	List<LaunchConfigEntity> retrieveLaunchConfigsById(List<Long> idsLaunchConfig);

	List<LaunchPreferredEntity> retrieveLaunchPreferedById(List<Long> idsLaunchPrefered);

}
