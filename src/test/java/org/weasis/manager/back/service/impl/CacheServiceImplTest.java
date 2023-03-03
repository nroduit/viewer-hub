package org.weasis.manager.back.service.impl;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.LinkedHashSet;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.weasis.manager.back.entity.PackageVersionEntity;
import org.weasis.manager.back.model.WeasisSearchCriteria;
import org.weasis.manager.back.model.config.FelixWeasisConfigProperties;
import org.weasis.manager.back.model.manifest.Manifest;
import org.weasis.manager.back.service.CacheService;

@ExtendWith(MockitoExtension.class)
@Slf4j
class CacheServiceImplTest {

	// Mocks
	private final RedisCacheManager redisCacheManagerMock = Mockito.mock(RedisCacheManager.class);

	private final RedisTemplate<String, Manifest> manifestRedisTemplateMock = Mockito.mock(RedisTemplate.class);

	private final RedisTemplate<String, PackageVersionEntity> packageVersionRedisTemplateMock = Mockito.mock(RedisTemplate.class);

	private final RedisTemplate<String, FelixWeasisConfigProperties> felixWeasisConfigPropertiesRedisTemplateMock = Mockito.mock(RedisTemplate.class);

	// Service
	private CacheService cacheService;

	@BeforeEach
	public void setUp() {
		cacheService = new CacheServiceImpl(redisCacheManagerMock, manifestRedisTemplateMock,
				packageVersionRedisTemplateMock, felixWeasisConfigPropertiesRedisTemplateMock);
	}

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

}
