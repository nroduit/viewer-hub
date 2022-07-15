package org.weasis.manager;

import com.vaadin.flow.spring.annotation.EnableVaadin;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.web.servlet.error.ErrorMvcAutoConfiguration;

//@SpringBootApplication(exclude = { /*SecurityAutoConfiguration.class *//*, com.vaadin.flow.spring.SpringBootAutoConfiguration.class */})
//@EnableWebFlux
//@EnableVaadin(value = "org.weasis.manager")
@SpringBootApplication(exclude = ErrorMvcAutoConfiguration.class)
// @EntityScan("org.karnak.backend.data.entity")
// @EnableJpaRepositories("org.karnak.backend.data.repo")
@EnableVaadin(value = "org.weasis.manager")
public class WeasisManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeasisManagerApplication.class, args);
	}

}
