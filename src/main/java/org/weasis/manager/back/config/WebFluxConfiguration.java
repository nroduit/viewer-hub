/// *
// * Copyright 2014-2022 the original author or authors.
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// * http://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// */
//
// package org.weasis.manager.back.config;
//
// import com.fasterxml.jackson.databind.ObjectMapper;
// import org.springframework.http.codec.ServerCodecConfigurer;
// import org.springframework.http.codec.json.Jackson2JsonDecoder;
// import org.springframework.http.codec.json.Jackson2JsonEncoder;
// import org.springframework.http.codec.xml.Jaxb2XmlDecoder;
// import org.springframework.http.codec.xml.Jaxb2XmlEncoder;
// import org.springframework.web.reactive.config.WebFluxConfigurer;
//
//// @Configuration
// public class WebFluxConfiguration implements WebFluxConfigurer {
//
//// @Override
//// public void extendMessageWriters(ServerCodecConfigurer configurer) {
//// configurer.registerDefaults(false);
//// configurer.customCodecs().register(mappingJackson2XmlHttpMessageConverter(new
/// Jackson2ObjectMapperBuilder()));
//// configurer.customCodecs().register(new StringHttpMessageConverter());
//// configurer.customCodecs().register(new MappingJackson2HttpMessageConverter());
//// }
//
// private final ObjectMapper objectMapper;
//
//
// public WebFluxConfiguration(ObjectMapper objectMapper) {
// this.objectMapper = objectMapper;
// }
//
//// @Override
//// public void addFormatters(FormatterRegistry registry) {
////// registry.addConverter(
////// (Converter<?, ?>) mappingJackson2XmlHttpMessageConverter(new
/// Jackson2ObjectMapperBuilder()));
////// registry.addConverter((Converter<?, ?>) new StringHttpMessageConverter());
////// registry.addConverter((Converter<?, ?>) new MappingJackson2HttpMessageConverter());
//// }
//
//// @Override
//// public void configureViewResolvers(ViewResolverRegistry registry) {
//
////// Jackson2xJsonEncoder encoder = new Jackson2JsonEncoder();
////// Jackson2XmlMessageConverter jackson2XmlMessageConverter = new
/// Jackson2XmlMessageConverter();
//// MappingJackson2XmlHttpMessageConverter mappingJackson2XmlHttpMessageConverter = new
/// MappingJackson2XmlHttpMessageConverter();
//// registry.defaultViews(new
/// HttpMessageWriterView(mappingJackson2XmlHttpMessageConverter));
//// }
//
// @Override
// public void configureHttpMessageCodecs(ServerCodecConfigurer configurer) {
// configurer.defaultCodecs().jackson2JsonEncoder(new Jackson2JsonEncoder(objectMapper));
// configurer.defaultCodecs().jackson2JsonDecoder(new Jackson2JsonDecoder(objectMapper));
// configurer.defaultCodecs().jaxb2Encoder(new Jaxb2XmlEncoder());
// configurer.defaultCodecs().jaxb2Decoder(new Jaxb2XmlDecoder());
// }
//
//// @Override
//// public void extendMessageWriters(List<HttpMessageWriter<?>> writers) {
//// writers.removeIf(Jackson2ServerHttpMessageWriter.class::isInstance);
////
//// List<Encoder<?>> sseDataEncoders = new ArrayList<>();
//// Jackson2JsonEncoder encoder = new Jackson2JsonEncoder(
//// Jackson2ObjectMapperBuilder.json().featuresToDisable(
//// SerializationFeature.WRITE_DATES_AS_TIMESTAMPS).build());
//// writers.add(new Jackson2ServerHttpMessageWriter(encoder));
//// sseDataEncoders.add(encoder);
//// HttpMessageWriter<Object> writer = new
/// ServerSentEventHttpMessageWriter(sseDataEncoders);
//// writers.add(new Jackson2ServerHttpMessageWriter(writer));
//// }
//
//
//// Jackson2ObjectMapperBuilder
//
//// @Bean
//// public MappingJackson2XmlHttpMessageConverter mappingJackson2XmlHttpMessageConverter(
//// Jackson2ObjectMapperBuilder builder) {
//// ObjectMapper mapper = builder.createXmlMapper(true).build();
//// // Set the xml tag to each xml serialization
//// ((XmlMapper) mapper).enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
//// return new MappingJackson2XmlHttpMessageConverter(mapper);
//// }
//
//// @Bean
//// public MappingJackson2XmlHttpMessageConverter mappingJackson2XmlHttpMessageConverter(
//// Jackson2ObjectMapperBuilder builder) {
//// ObjectMapper mapper = builder
//// .createXmlMapper(true)
//// .build();
////
//// MappingJackson2XmlHttpMessageConverter converter = new
/// MappingJackson2XmlHttpMessageConverter(mapper);
//// converter.setSupportedMediaTypes(Arrays.asList(
//// MediaType.APPLICATION_XML,
//// MediaType.TEXT_HTML));
////
//// return converter;
//// }
//
// }
