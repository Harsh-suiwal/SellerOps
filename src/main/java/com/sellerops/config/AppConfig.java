package com.sellerops.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

/** Starting point of the Spring configuration. */
@Configuration
@ComponentScan("com.sellerops")
@PropertySource("classpath:application.properties")
public class AppConfig {

    /** All code asks this clock for the time, so the time can be controlled in one place. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public static PropertySourcesPlaceholderConfigurer placeholders() {
        return new PropertySourcesPlaceholderConfigurer();
    }
}
