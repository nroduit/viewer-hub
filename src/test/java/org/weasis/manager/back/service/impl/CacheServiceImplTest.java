package org.weasis.manager.back.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.Cache.ValueWrapper;
import org.springframework.cache.support.SimpleValueWrapper;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.weasis.manager.back.constant.CacheName;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;

@ExtendWith(MockitoExtension.class)
@Slf4j
class CacheServiceImplTest {

	// Mocks

	@Mock
	private Cache manifestCacheMock;

	@Mock
	private Cache packageVersionCacheMock;

	@Mock
	private RedisCacheManager redisCacheManagerMock;

	@Mock
	private RedisTemplate<String, Manifest> manifestRedisTemplateMock;

	@Mock
	private RedisTemplate<String, PackageVersionEntity> packageVersionRedisTemplateMock;

	private ValueWrapper manifestValueWrapper;

	private ValueWrapper packageVersionValueWrapper;

	private Manifest manifest;

	private PackageVersionEntity packageVersionEntity;

	// Service
	private CacheService cacheService;

	@BeforeEach
	public void setUp() {
		// Init data
		manifest = new Manifest();
		manifest.setUid("uid");
		manifestValueWrapper = new SimpleValueWrapper(manifest);

		packageVersionEntity = new PackageVersionEntity();
		packageVersionEntity.setVersionNumber("4.1.0");
		packageVersionValueWrapper = new SimpleValueWrapper(packageVersionEntity);

		// Mock cache manager
		when(redisCacheManagerMock.getCache(CacheName.MANIFEST)).thenReturn(manifestCacheMock);
		when(redisCacheManagerMock.getCache(CacheName.PACKAGE_VERSION)).thenReturn(packageVersionCacheMock);

		cacheService = new CacheServiceImpl(redisCacheManagerMock, manifestRedisTemplateMock,
				packageVersionRedisTemplateMock);
	}

	// ============================= Manifest ================================

	@Test
	void when_searchParametersChange_then_keyBuiltShouldBeDifferent() {
		// Build keys
		WeasisSearchCriteria weasisSearchCriteria = new WeasisSearchCriteria();
		weasisSearchCriteria.setArchive(new LinkedHashSet<>(List.of("A", "B")));
		String key = cacheService.constructManifestKeyDependingOnSearchParameters(weasisSearchCriteria);
		weasisSearchCriteria.getArchive().add("C");
		String keyToCompare = cacheService.constructManifestKeyDependingOnSearchParameters(weasisSearchCriteria);

		// Test keys
		assertNotEquals(key, keyToCompare);
	}

	@Test
	void given_newEntryInCache_when_addingInManifestCache_then_shouldReturnManifestAdded(){
		// Given
		when(manifestCacheMock.putIfAbsent(anyString(), any(Manifest.class))).thenReturn(manifestValueWrapper);

		// When
		Manifest manifestReturned = cacheService.putManifest("hash", manifest);

		// Then
		assertThat(manifestReturned).isNotNull();
		assertThat(manifestReturned.getUid()).isEqualTo("uid");
	}

	@Test
	void given_existingEntryInManifestCache_when_retrievingThisEntry_then_shouldReturnExistingManifest(){
		// Given
		when(manifestCacheMock.get(anyString())).thenReturn(manifestValueWrapper);

		// When
		Manifest manifestReturned = cacheService.getManifest("hash");

		// Then
		assertThat(manifestReturned).isNotNull();
		assertThat(manifestReturned.getUid()).isEqualTo("uid");
	}

	@Test
	void given_existingEntryInManifestCache_when_removingThisEntry_then_shouldRemoveEntry() {
		// Given
		doCallRealMethod().when(manifestCacheMock).evictIfPresent(any());

		// When
		cacheService.removeManifest("hash");

		// Then
		verify(manifestCacheMock, times(1)).evictIfPresent("hash");
	}

	@Test
	void given_existingEntriesInManifestCache_when_retrievingTheseEntries_then_shouldReturnExistingManifests(){
		// Given
		when(manifestCacheMock.get(anyString())).thenReturn(manifestValueWrapper);
		when(manifestRedisTemplateMock.keys(anyString())).thenReturn(Set.of(CacheName.MANIFEST+"::"+"hash"));

		// When
		Collection<Manifest> manifestsReturned = cacheService.getAllManifest();

		// Then
		assertNotNull(manifestsReturned);
		assertThat(manifestsReturned).hasSize(1);
		assertTrue(manifestsReturned.contains(manifest));
	}

	@Test
	void given_existingEntryInManifestCache_when_removingAllEntries_then_shouldRemoveEntries() {
		// Given
		doCallRealMethod().when(manifestCacheMock).evictIfPresent(any());
		when(manifestRedisTemplateMock.keys(anyString())).thenReturn(Set.of(CacheName.MANIFEST + "::" + "hash"));

		// When
		cacheService.removeAllManifest();

		// Then
		verify(manifestCacheMock, times(1)).evictIfPresent("hash");

	}

	// ============================= Package Version =========================

	@Test
	void given_newEntryInCache_when_addingInPackageVersionCache_then_shouldReturnPackageVersionAdded(){
		// Given
		when(packageVersionCacheMock.putIfAbsent(anyString(), any(PackageVersionEntity.class))).thenReturn(packageVersionValueWrapper);

		// When
		PackageVersionEntity packageVersionReturned = cacheService.putPackageVersion("versionRequested", packageVersionEntity);

		// Then
		assertThat(packageVersionReturned).isNotNull();
		assertThat(packageVersionReturned.getVersionNumber()).isEqualTo("4.1.0");
	}

	@Test
	void given_existingEntryInPackageVersionCache_when_retrievingThisEntry_then_shouldReturnExistingPackageVersion(){
		// Given
		when(packageVersionCacheMock.get(anyString())).thenReturn(packageVersionValueWrapper);

		// When
		PackageVersionEntity packageVersionReturned = cacheService.getPackageVersion("versionRequested");

		// Then
		assertThat(packageVersionReturned).isNotNull();
		assertThat(packageVersionReturned.getVersionNumber()).isEqualTo("4.1.0");
	}

	@Test
	void given_existingEntryInPackageVersionCache_when_removingThisEntry_then_shouldRemoveEntry() {
		// Given
		doCallRealMethod().when(packageVersionCacheMock).evictIfPresent(any());

		// When
		cacheService.removePackageVersion("versionRequested");

		// Then
		verify(packageVersionCacheMock, times(1)).evictIfPresent("versionRequested");
	}

	@Test
	void given_existingEntriesInPackageVersionCache_when_retrievingTheseEntries_then_shouldReturnExistingPackageVersions(){
		// Given
		when(packageVersionCacheMock.get(anyString())).thenReturn(packageVersionValueWrapper);
		when(packageVersionRedisTemplateMock.keys(anyString())).thenReturn(Set.of(CacheName.PACKAGE_VERSION+"::"+"versionRequested"));

		// When
		Collection<PackageVersionEntity> allPackageVersion = cacheService.getAllPackageVersion();

		// Then
		assertNotNull(allPackageVersion);
		assertThat(allPackageVersion).hasSize(1);
		assertTrue(allPackageVersion.contains(packageVersionEntity));
	}

	@Test
	void given_existingEntryInPackageVersionCache_when_removingAllEntries_then_shouldRemoveEntries() {
		// Given
		doCallRealMethod().when(packageVersionCacheMock).evictIfPresent(any());
		when(packageVersionRedisTemplateMock.keys(anyString()))
			.thenReturn(Set.of(CacheName.PACKAGE_VERSION + "::" + "versionRequested"));

		// When
		cacheService.removeAllPackageVersion();

		// Then
		verify(packageVersionCacheMock, times(1)).evictIfPresent("versionRequested");
	}

}
