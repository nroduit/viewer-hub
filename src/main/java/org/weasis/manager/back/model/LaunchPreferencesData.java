package org.weasis.manager.back.model;

import jakarta.validation.Valid;
import org.weasis.manager.back.entity.TargetEntity;

import java.io.Serializable;

public class LaunchPreferencesData implements Serializable {

	private static final long serialVersionUID = -9013426396991181596L;

	@Valid
	private final TargetEntity target;

	private final WeasisConfig weasisConfig;

	private PreferenceLaunch preferenceLaunch;

	private WeasisConfig preferenceConfig;

	private String preferenceVersion;

	public LaunchPreferencesData(TargetEntity target, WeasisConfig weasisConfig) {
		this.target = target;
		this.weasisConfig = weasisConfig;
	}

	public LaunchPreferencesData(TargetEntity target, WeasisConfig weasisConfig, PreferenceLaunch preferenceLaunch,
			WeasisConfig preferenceConfig, String preferenceVersion) {
		this.target = target;
		this.weasisConfig = weasisConfig;
		this.preferenceLaunch = preferenceLaunch;
		this.preferenceConfig = preferenceConfig;
		this.preferenceVersion = preferenceVersion;
	}

	public LaunchPreferencesData clone(LaunchPreferencesData objectToCopy) {
		return new LaunchPreferencesData(objectToCopy.getTarget(), objectToCopy.getWeasisConfig(),
				objectToCopy.getPreferenceLaunch(), objectToCopy.getPreferenceConfig(),
				objectToCopy.getPreferenceVersion());
	}

	public TargetEntity getTarget() {
		return target;
	}

	public WeasisConfig getWeasisConfig() {
		return weasisConfig;
	}

	public PreferenceLaunch getPreferenceLaunch() {
		return preferenceLaunch;
	}

	public void setPreferenceLaunch(PreferenceLaunch preferenceLaunch) {
		this.preferenceLaunch = preferenceLaunch;
	}

	public WeasisConfig getPreferenceConfig() {
		return preferenceConfig;
	}

	public void setPreferenceConfig(WeasisConfig preferenceConfig) {
		this.preferenceConfig = preferenceConfig;
	}

	public String getPreferenceVersion() {
		return preferenceVersion;
	}

	public void setPreferenceVersion(String preferenceVersion) {
		this.preferenceVersion = preferenceVersion;
	}

}
