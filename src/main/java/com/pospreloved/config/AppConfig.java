package com.pospreloved.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@ComponentScan(basePackages = "com.pospreloved")
@PropertySource("classpath:db.properties")
@EnableTransactionManagement
public class AppConfig {
}
