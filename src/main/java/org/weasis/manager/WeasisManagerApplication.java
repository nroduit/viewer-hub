package org.weasis.manager;

import com.vaadin.flow.spring.annotation.EnableVaadin;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableVaadin(value = "org.weasis.manager")
@EnableAsync
public class WeasisManagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(WeasisManagerApplication.class, args);
	}

}
