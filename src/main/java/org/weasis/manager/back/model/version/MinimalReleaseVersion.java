package org.weasis.manager.back.model.version;

import org.weasis.manager.back.util.VersionUtil;

import java.util.Objects;

/**
 * Model which represents the different versions released with its minimal native version
 */
public class MinimalReleaseVersion {

	private String releaseVersion;

	private String minimalVersion;

	private String i18nVersion;

	/**
	 * Empty constructor
	 */
	public MinimalReleaseVersion() {
		// Empty constructor
	}

	/**
	 * Constructor with parameters
	 * @param releaseVersion Release Version
	 * @param minimalVersion Minimal Version
	 */
	public MinimalReleaseVersion(String releaseVersion, String minimalVersion, String i18nVersion) {
		this.releaseVersion = releaseVersion;
		this.minimalVersion = minimalVersion;
		this.i18nVersion = i18nVersion;
	}

	public String getReleaseVersion() {
		return releaseVersion;
	}

	public void setReleaseVersion(String releaseVersion) {
		this.releaseVersion = releaseVersion;
	}

	public String getMinimalVersion() {
		return minimalVersion;
	}

	public void setMinimalVersion(String minimalVersion) {
		this.minimalVersion = minimalVersion;
	}

	public String getI18nVersion() {
		return i18nVersion;
	}

	public void setI18nVersion(String i18nVersion) {
		this.i18nVersion = i18nVersion;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		MinimalReleaseVersion that = (MinimalReleaseVersion) o;
		return Objects.equals(releaseVersion, that.releaseVersion)
				&& Objects.equals(minimalVersion, that.minimalVersion) && Objects.equals(i18nVersion, that.i18nVersion);
	}

	@Override
	public int hashCode() {
		return Objects.hash(releaseVersion, minimalVersion, i18nVersion);
	}

	public void cleaningQualifierForReleaseAndMinimalVersion() {
		// Release version
		String releaseVersionWithoutQualifier = VersionUtil.retrieveVersionWithoutQualifier(releaseVersion);
		releaseVersion = releaseVersionWithoutQualifier != null ? releaseVersionWithoutQualifier : releaseVersion;

		// Minimal version
		String minimalVersionWithoutQualifier = VersionUtil.retrieveVersionWithoutQualifier(minimalVersion);
		minimalVersion = minimalVersionWithoutQualifier != null ? minimalVersionWithoutQualifier : minimalVersion;
	}

}
