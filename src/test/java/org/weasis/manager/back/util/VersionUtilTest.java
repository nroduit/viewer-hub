package org.weasis.manager.back.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VersionUtilTest {

	@Test
	void when_versionWithQualifier_should_retrieveOnlyVersion() {
		String versionToTest = "4.2.0-HUG";
		String toTest = VersionUtil.retrieveVersionWithoutQualifier(versionToTest);
		assertThat(toTest).isEqualTo("4.2.0");
	}

	@Test
	void when_versionWithQualifier_should_retrieveOnlyQualifier() {
		String versionToTest = "4.2.0-HUG";
		String toTest = VersionUtil.retrieveQualifierWithoutVersion(versionToTest);
		assertThat(toTest).isEqualTo("-HUG");
	}

	@Test
	void when_versionWithoutQualifier_should_retrieveVersionRequested() {
		String versionToTest = "4.2.0";
		String toTest = VersionUtil.retrieveVersionWithoutQualifier(versionToTest);
		assertThat(toTest).isEqualTo("4.2.0");
	}

	@Test
	void when_versionWithoutQualifier_should_retrieveBlank() {
		String versionToTest = "4.2.0";
		String toTest = VersionUtil.retrieveQualifierWithoutVersion(versionToTest);
		assertThat(toTest).isBlank();
	}

}
