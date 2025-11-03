package edu.epam.rd.autotasks.gymcrm.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan(basePackages = "edu.epam.rd.autotasks.gymcrm")
@PropertySource("classpath:application.properties")
public class AppConfig {

}
