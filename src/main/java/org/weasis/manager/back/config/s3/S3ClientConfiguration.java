/*
 * Copyright 2014-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.weasis.manager.back.config.s3;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.async.SdkAsyncHttpClient;
import software.amazon.awssdk.http.nio.netty.NettyNioAsyncHttpClient;
import software.amazon.awssdk.services.s3.S3AsyncClient;
import software.amazon.awssdk.services.s3.S3AsyncClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.time.Duration;

@Slf4j
@Configuration
public class S3ClientConfiguration {

	private final S3ClientConfigurationProperties s3ClientConfigurationProperties;

	@Autowired
	public S3ClientConfiguration(S3ClientConfigurationProperties s3ClientConfigurationProperties) {
		this.s3ClientConfigurationProperties = s3ClientConfigurationProperties;
	}

	@Bean
	@RefreshScope
	public S3AsyncClient s3AsyncClient() {
		SdkAsyncHttpClient httpClient = NettyNioAsyncHttpClient.builder()
			.writeTimeout(Duration.ZERO)
			.maxConcurrency(this.s3ClientConfigurationProperties.getMaxConcurrency())
			.build();
		S3Configuration serviceConfiguration = S3Configuration.builder()
			.checksumValidationEnabled(false)
			.chunkedEncodingEnabled(true)
			.pathStyleAccessEnabled(true)
			.build();

		// TODO: utiliser le crt s3 client pour multipart upload/download
		// S3AsyncClientBuilder clientBuilder = S3AsyncClient.crtBuilder()
		S3AsyncClientBuilder clientBuilder = S3AsyncClient.builder()
			.httpClient(httpClient)
			.region(this.s3ClientConfigurationProperties.getRegion())
			.credentialsProvider(StaticCredentialsProvider
				.create(AwsBasicCredentials.create(this.s3ClientConfigurationProperties.getAccessKeyId(),
						this.s3ClientConfigurationProperties.getSecretAccessKey())))
			.serviceConfiguration(serviceConfiguration);
		if (this.s3ClientConfigurationProperties.getEndpoint() != null) {
			clientBuilder = clientBuilder.endpointOverride(this.s3ClientConfigurationProperties.getEndpoint());
		}
		return clientBuilder.build();
	}

}
