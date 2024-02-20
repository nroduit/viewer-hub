package org.weasis.manager.back.config;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;
import org.springframework.web.servlet.view.freemarker.FreeMarkerViewResolver;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class FreemarkerConfiguration implements BeanPostProcessor {

	@Value("${weasis-manager.server.url}")
	private String weasisManagerServerUrl;

	@Override
	public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof FreeMarkerConfigurer configurer) {
			Map<String, Object> sharedVariables = new HashMap<>();
			sharedVariables.put("weasisManagerServerUrl", weasisManagerServerUrl);
			configurer.setFreemarkerVariables(sharedVariables);
		}
		else if (bean instanceof FreeMarkerViewResolver resolver) {
			resolver.setContentType(MediaType.TEXT_XML_VALUE + ";charset=UTF-8");
		}
		return bean;
	}

}