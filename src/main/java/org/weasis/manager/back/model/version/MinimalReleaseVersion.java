package org.weasis.manager.back.model.version;

import java.util.Objects;

/**
 * Model which represents the different versions released with its minimal native version
 */
public class MinimalReleaseVersion {

	private String releaseVersion;

	private String minimalVersion;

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
				&& Objects.equals(minimalVersion, that.minimalVersion);
	}

	@Override
	public int hashCode() {
		return Objects.hash(releaseVersion, minimalVersion);
	}

}
