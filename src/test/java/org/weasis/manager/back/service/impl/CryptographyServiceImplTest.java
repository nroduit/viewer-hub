package org.weasis.manager.back.service.impl;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CryptographyServiceImplTest {

	private CryptographyServiceImpl cryptographyService;

	@BeforeEach
	void init() {
		// Init service
		cryptographyService = new CryptographyServiceImpl(true, "password", "5c0744940b5c369b");
	}

	@Test
	@DisplayName("When encoding/decoding should retrieve original value")
	void when_encodingDecodingText_should_retrieveOriginalValue() {
		// Encode
		String toTestEncoded = cryptographyService.encode("test");
		assertThat(toTestEncoded).isNotEqualTo("test");

		// Decode
		String toTestDecoded = cryptographyService.decode(toTestEncoded);
		assertThat(toTestDecoded).isEqualTo("test");
	}

}
