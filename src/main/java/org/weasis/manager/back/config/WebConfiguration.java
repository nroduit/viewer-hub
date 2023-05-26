package org.weasis.manager.back.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Configuration for the Spring MVC part, serialization/deserialization Jackson, resources
 * packages
 */
@Configuration
@EnableWebMvc
public class WebConfiguration implements WebMvcConfigurer {

	@Value("${weasis-manager.resources-packages.weasis.path}")
	private String weasisManagerResourcesPackagesWeasisPath;

	@Override
	public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
		converters.add(mappingJackson2XmlHttpMessageConverter(new Jackson2ObjectMapperBuilder()));
		converters.add(new StringHttpMessageConverter());
		converters.add(new ByteArrayHttpMessageConverter());
		converters.add(new MappingJackson2HttpMessageConverter());
	}

	/**
	 * Setup of the xml jackson mapper
	 * @param builder Builder
	 * @return Converter built
	 */
	@Bean
	public MappingJackson2XmlHttpMessageConverter mappingJackson2XmlHttpMessageConverter(
			Jackson2ObjectMapperBuilder builder) {
		ObjectMapper mapper = builder.createXmlMapper(true).build();
		// Set the xml tag to each xml serialization
		((XmlMapper) mapper).enable(ToXmlGenerator.Feature.WRITE_XML_DECLARATION);
		return new MappingJackson2XmlHttpMessageConverter(mapper);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// resource handler for images, icons, packages
		registry.addResourceHandler("/img/**").addResourceLocations("classpath:META-INF/resources/img/");
		registry.addResourceHandler("/icons/**").addResourceLocations("classpath:META-INF/resources/icons/");
		registry.addResourceHandler("/logo/**").addResourceLocations("classpath:META-INF/resources/logo/");
		registry.addResourceHandler("/weasis/**")
			.addResourceLocations("file:%s/".formatted(weasisManagerResourcesPackagesWeasisPath));
	}

}