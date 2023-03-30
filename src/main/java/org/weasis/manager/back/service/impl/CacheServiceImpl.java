package org.weasis.manager.back.service.impl;

import java.util.Collection;
import java.util.Objects;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.Cache.ValueWrapper;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.constant.CacheName;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;

@Service
public class CacheServiceImpl implements CacheService {

	private static final String KEY_SEPARATOR = "::";

	private final Cache manifestCache;

	private final Cache packageVersionCache;

	// private final Cache felixWeasisConfigPropertiesCache;

	private final RedisTemplate<String, Manifest> manifestRedisTemplate;

	private final RedisTemplate<String, PackageVersionEntity> packageVersionRedisTemplate;

	// private final RedisTemplate<String, FelixWeasisConfigProperties>
	// felixWeasisConfigPropertiesRedisTemplate;

	private final RedisCacheManager redisCacheManager;

	private final String prefixKeySearchManifestCache;

	private final String prefixKeySearchPackageVersionCache;

	// private final String prefixKeySearchFelixWeasisConfigPropertiesCache;

	private final String patternSearchAllKeysManifestCache;

	private final String patternSearchAllKeysPackageVersionCache;

	// private final String patternSearchAllKeysFelixWeasisConfigPropertiesCache;

	@Autowired
	public CacheServiceImpl(RedisCacheManager redisCacheManager, RedisTemplate<String, Manifest> manifestRedisTemplate,
			RedisTemplate<String, PackageVersionEntity> packageVersionRedisTemplate/*
																					 * ,
																					 * RedisTemplate
																					 * <
																					 * String,
																					 * FelixWeasisConfigProperties>
																					 * felixWeasisConfigPropertiesRedisTemplate
																					 */) {
		this.redisCacheManager = redisCacheManager;
		this.manifestCache = redisCacheManager.getCache(CacheName.MANIFEST);
		this.packageVersionCache = redisCacheManager.getCache(CacheName.PACKAGE_VERSION);
		// this.felixWeasisConfigPropertiesCache =
		// redisCacheManager.getCache(CacheName.FELIX_WEASIS_CONFIG_PROPERTIES);
		this.manifestRedisTemplate = manifestRedisTemplate;
		this.packageVersionRedisTemplate = packageVersionRedisTemplate;
		// this.felixWeasisConfigPropertiesRedisTemplate =
		// felixWeasisConfigPropertiesRedisTemplate;
		this.prefixKeySearchManifestCache = "%s%s".formatted(CacheName.MANIFEST, KEY_SEPARATOR);
		this.prefixKeySearchPackageVersionCache = "%s%s".formatted(CacheName.PACKAGE_VERSION, KEY_SEPARATOR);
		// this.prefixKeySearchFelixWeasisConfigPropertiesCache = "%s%s"
		// .formatted(CacheName.FELIX_WEASIS_CONFIG_PROPERTIES, KEY_SEPARATOR);
		this.patternSearchAllKeysManifestCache = "%s*".formatted(prefixKeySearchManifestCache);
		this.patternSearchAllKeysPackageVersionCache = "%s*".formatted(prefixKeySearchPackageVersionCache);
		// this.patternSearchAllKeysFelixWeasisConfigPropertiesCache = "%s*"
		// .formatted(prefixKeySearchFelixWeasisConfigPropertiesCache);
	}

	// ================= Manifest ====================

	@Override
	public String constructManifestKeyDependingOnSearchParameters(@Valid SearchCriteria searchCriteria) {
		return String.valueOf(searchCriteria.hashCode());
	}

	@Override
	public Manifest putManifest(String key, Manifest manifest) {
		ValueWrapper valueFromCache = manifestCache.putIfAbsent(key, manifest);
		return valueFromCache != null ? (Manifest) valueFromCache.get() : null;
	}

	@Override
	public Manifest getManifest(String key) {
		ValueWrapper valueFromCache = manifestCache.get(key);
		return valueFromCache != null ? (Manifest) valueFromCache.get() : null;
	}

	@Override
	public void removeManifest(String key) {
		manifestCache.evictIfPresent(key);
	}

	@Override
	public Collection<Manifest> getAllManifest() {
		return Objects.requireNonNull(manifestRedisTemplate.keys(patternSearchAllKeysManifestCache))
			.stream()
			.filter(Objects::nonNull)
			.filter(c -> c.length() > prefixKeySearchManifestCache.length())
			.map(k -> {
				ValueWrapper keyValue = manifestCache.get(k.substring(prefixKeySearchManifestCache.length()));
				return keyValue != null ? (Manifest) keyValue.get() : null;
			})
			.toList();
	}

	@Override
	public void removeAllManifest() {
		Objects.requireNonNull(manifestRedisTemplate.keys(patternSearchAllKeysManifestCache))
			.stream()
			.filter(Objects::nonNull)
			.filter(c -> c.length() > prefixKeySearchManifestCache.length())
			.forEach(k -> removeManifest(k.substring(prefixKeySearchManifestCache.length())));
	}

	// ================= Package Version ====================

	@Override
	public PackageVersionEntity putPackageVersion(String versionRequested, PackageVersionEntity versionToUse) {
		ValueWrapper valueFromCache = packageVersionCache.putIfAbsent(versionRequested, versionToUse);
		return valueFromCache != null ? (PackageVersionEntity) valueFromCache.get() : null;
	}

	@Override
	public PackageVersionEntity getPackageVersion(String versionRequested) {
		ValueWrapper valueFromCache = packageVersionCache.get(versionRequested);
		return valueFromCache != null ? (PackageVersionEntity) valueFromCache.get() : null;
	}

	@Override
	public void removePackageVersion(String versionRequested) {
		packageVersionCache.evictIfPresent(versionRequested);
	}

	@Override
	public Collection<PackageVersionEntity> getAllPackageVersion() {
		return Objects.requireNonNull(packageVersionRedisTemplate.keys(patternSearchAllKeysPackageVersionCache))
			.stream()
			.filter(Objects::nonNull)
			.filter(c -> c.length() > prefixKeySearchPackageVersionCache.length())
			.map(k -> {
				ValueWrapper keyValue = packageVersionCache
					.get(k.substring(prefixKeySearchPackageVersionCache.length()));
				return keyValue != null ? (PackageVersionEntity) keyValue.get() : null;
			})
			.toList();
	}

	@Override
	public void removeAllPackageVersion() {
		Objects.requireNonNull(packageVersionRedisTemplate.keys(patternSearchAllKeysPackageVersionCache))
			.stream()
			.filter(Objects::nonNull)
			.filter(c -> c.length() > prefixKeySearchPackageVersionCache.length())
			.forEach(k -> removePackageVersion(k.substring(prefixKeySearchPackageVersionCache.length())));
	}

	// ================= Felix Weasis Configuration Properties ====================

	// @Override
	// public String constructConfigurationPropertiesKey(Long packageVersionId,
	// Long launchConfigId, Long groupId) {
	// String keyToReturn = null;
	// if (packageVersionId != null && launchConfigId != null && groupId != null) {
	// keyToReturn = "%d%s%d%s%d".formatted(packageVersionId, StringUtil.HYPHEN,
	// launchConfigId,
	// StringUtil.HYPHEN, groupId);
	// } else if (packageVersionId != null && launchConfigId != null) {
	// keyToReturn = "%d%s%d".formatted(packageVersionId, StringUtil.HYPHEN,
	// launchConfigId);
	// }
	// else if (packageVersionId != null) {
	// keyToReturn = packageVersionId.toString();
	// }
	// else {
	// throw new TechnicalException("Error in cache when determining key for configuration
	// properties: package version null");
	// }
	// return keyToReturn;
	// }

	// @Override
	// public FelixWeasisConfigProperties putFelixWeasisConfigProperties(String key,
	// FelixWeasisConfigProperties felixWeasisConfigProperties) {
	// ValueWrapper valueFromCache = felixWeasisConfigPropertiesCache.putIfAbsent(key,
	// felixWeasisConfigProperties);
	// return valueFromCache != null ? (FelixWeasisConfigProperties) valueFromCache.get()
	// : null;
	// }
	//
	// @Override
	// public FelixWeasisConfigProperties getFelixWeasisConfigProperties(String key) {
	// ValueWrapper valueFromCache = felixWeasisConfigPropertiesCache.get(key);
	// return valueFromCache != null ? (FelixWeasisConfigProperties) valueFromCache.get()
	// : null;
	// }
	//
	// @Override
	// public void removeFelixWeasisConfigProperties(String key) {
	// felixWeasisConfigPropertiesCache.evictIfPresent(key);
	// }
	//
	// @Override
	// public Collection<FelixWeasisConfigProperties> getAllFelixWeasisConfigProperties()
	// {
	// return Objects
	// .requireNonNull(felixWeasisConfigPropertiesRedisTemplate
	// .keys(patternSearchAllKeysFelixWeasisConfigPropertiesCache))
	// .stream().filter(Objects::nonNull)
	// .filter(c -> c.length() >
	// prefixKeySearchFelixWeasisConfigPropertiesCache.length()).map(k -> {
	// ValueWrapper keyValue = felixWeasisConfigPropertiesCache
	// .get(k.substring(prefixKeySearchFelixWeasisConfigPropertiesCache.length()));
	// return keyValue != null ? (FelixWeasisConfigProperties) keyValue.get() : null;
	// }).toList();
	// }
	//
	// @Override
	// public void removeAllFelixWeasisConfigProperties() {
	// Objects.requireNonNull(
	// felixWeasisConfigPropertiesRedisTemplate.keys(patternSearchAllKeysFelixWeasisConfigPropertiesCache))
	// .stream().filter(Objects::nonNull)
	// .filter(c -> c.length() > prefixKeySearchFelixWeasisConfigPropertiesCache.length())
	// .forEach(k -> removeFelixWeasisConfigProperties(
	// k.substring(prefixKeySearchFelixWeasisConfigPropertiesCache.length())));
	// }

}
