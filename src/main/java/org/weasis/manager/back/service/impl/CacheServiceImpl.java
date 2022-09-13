package org.weasis.manager.back.service.impl;

import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.Cache.ValueWrapper;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.weasis.manager.back.model.SearchCriteria;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;

@Service
public class CacheServiceImpl implements CacheService {


  private static final String KEY_SEPARATOR = "::";
  private static final String CACHE_NAME = "weasis.manifest";

  private final Cache cache;
  private final RedisTemplate<String, Manifest> redisTemplate;

  private final RedisCacheManager redisCacheManager;

  private final String prefixKeySearchCache;
  private final String patternSearchAllKeysCache;


  @Autowired
  public CacheServiceImpl(RedisCacheManager redisCacheManager, RedisTemplate<String, Manifest> redisTemplate) {
    this.redisCacheManager = redisCacheManager;
    this.cache = redisCacheManager.getCache("weasis.manifest");
    this.redisTemplate = redisTemplate;
    this.prefixKeySearchCache = "%s%s".formatted(CACHE_NAME, KEY_SEPARATOR);
    this.patternSearchAllKeysCache = "%s*".formatted(prefixKeySearchCache);
  }

  @Override
  public String constructKeyDependingOnSearchParameters(SearchCriteria searchCriteria) {
    return String.valueOf(searchCriteria.hashCode());
  }

  @Override
  public Manifest put(String key, Manifest manifest) {
    ValueWrapper valueFromCache = cache.putIfAbsent(key, manifest);
    return valueFromCache != null ? (Manifest) valueFromCache.get() : null;
  }

  @Override
  public Manifest get(String key) {
    ValueWrapper valueFromCache = cache.get(key);
    return valueFromCache != null ? (Manifest) valueFromCache.get() : null;
  }

  @Override
  public void remove(String key) {
    cache.evictIfPresent(key);
  }

  @Override
  public Collection<Manifest> getAll() {
    return Objects.requireNonNull(redisTemplate.keys(patternSearchAllKeysCache)).stream()
        .filter(Objects::nonNull)
        .filter(c -> c.length() > prefixKeySearchCache.length())
        .map(
            k -> {
              ValueWrapper keyValue = cache.get(k.substring(prefixKeySearchCache.length()));
              return keyValue != null ? (Manifest) keyValue.get() : null;
            })
        .collect(Collectors.toList());
  }

  @Override
  public void removeAll() {
    Objects.requireNonNull(redisTemplate.keys(patternSearchAllKeysCache)).stream()
        .filter(Objects::nonNull)
        .filter(c -> c.length() > prefixKeySearchCache.length())
        .forEach(k -> remove(k.substring(prefixKeySearchCache.length())));
  }
}
