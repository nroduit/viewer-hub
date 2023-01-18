package org.weasis.manager.back.service.impl;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.Cache.ValueWrapper;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.constant.CacheName;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;

@Service
public class CacheServiceImpl implements CacheService {

	private static final String KEY_SEPARATOR = "::";

	private final Cache manifestCache;

	private final Cache packageVersionCache;

	private final RedisTemplate<String, Manifest> manifestRedisTemplate;

	private final RedisTemplate<String, String> packageVersionRedisTemplate;

	private final RedisCacheManager redisCacheManager;

	private final String prefixKeySearchManifestCache;

	private final String prefixKeySearchPackageVersionCache;

	private final String patternSearchAllKeysManifestCache;

	private final String patternSearchAllKeysPackageVersionCache;

	@Autowired
	public CacheServiceImpl(RedisCacheManager redisCacheManager, RedisTemplate<String, Manifest> manifestRedisTemplate,
			RedisTemplate<String, String> packageVersionRedisTemplate) {
		this.redisCacheManager = redisCacheManager;
		this.manifestCache = redisCacheManager.getCache(CacheName.MANIFEST);
		this.packageVersionCache = redisCacheManager.getCache(CacheName.PACKAGE_VERSION);
		this.manifestRedisTemplate = manifestRedisTemplate;
		this.packageVersionRedisTemplate = packageVersionRedisTemplate;
		this.prefixKeySearchManifestCache = "%s%s".formatted(CacheName.MANIFEST, KEY_SEPARATOR);
		this.prefixKeySearchPackageVersionCache = "%s%s".formatted(CacheName.PACKAGE_VERSION, KEY_SEPARATOR);
		this.patternSearchAllKeysManifestCache = "%s*".formatted(prefixKeySearchManifestCache);
		this.patternSearchAllKeysPackageVersionCache = "%s*".formatted(prefixKeySearchPackageVersionCache);
	}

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
		return Objects.requireNonNull(manifestRedisTemplate.keys(patternSearchAllKeysManifestCache)).stream()
				.filter(Objects::nonNull).filter(c -> c.length() > prefixKeySearchManifestCache.length()).map(k -> {
					ValueWrapper keyValue = manifestCache.get(k.substring(prefixKeySearchManifestCache.length()));
					return keyValue != null ? (Manifest) keyValue.get() : null;
				}).collect(Collectors.toList());
	}

	@Override
	public void removeAllManifest() {
		Objects.requireNonNull(manifestRedisTemplate.keys(patternSearchAllKeysManifestCache)).stream()
				.filter(Objects::nonNull).filter(c -> c.length() > prefixKeySearchManifestCache.length())
				.forEach(k -> removeManifest(k.substring(prefixKeySearchManifestCache.length())));
	}

	@Override
	public String putPackageVersion(String versionRequested, String versionToUse) {
		ValueWrapper valueFromCache = packageVersionCache.putIfAbsent(versionRequested, versionToUse);
		return valueFromCache != null ? (String) valueFromCache.get() : null;
	}

	@Override
	public String getPackageVersion(String versionRequested) {
		ValueWrapper valueFromCache = packageVersionCache.get(versionRequested);
		return valueFromCache != null ? (String) valueFromCache.get() : null;
	}

	@Override
	public void removePackageVersion(String versionRequested) {
		packageVersionCache.evictIfPresent(versionRequested);
	}

	@Override
	public Collection<String> getAllPackageVersion() {
		return Objects.requireNonNull(packageVersionRedisTemplate.keys(patternSearchAllKeysPackageVersionCache))
				.stream().filter(Objects::nonNull).filter(c -> c.length() > prefixKeySearchPackageVersionCache.length())
				.map(k -> {
					ValueWrapper keyValue = packageVersionCache
							.get(k.substring(prefixKeySearchPackageVersionCache.length()));
					return keyValue != null ? (String) keyValue.get() : null;
				}).collect(Collectors.toList());
	}

	@Override
	public void removeAllPackageVersion() {
		Objects.requireNonNull(packageVersionRedisTemplate.keys(patternSearchAllKeysPackageVersionCache)).stream()
				.filter(Objects::nonNull).filter(c -> c.length() > prefixKeySearchPackageVersionCache.length())
				.forEach(k -> removePackageVersion(k.substring(prefixKeySearchPackageVersionCache.length())));
	}

}
