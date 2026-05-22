package com.enterprise.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * UserServiceApplication — Main entry point for User Service
 *
 * @SpringBootApplication is a meta-annotation that combines:
 *
 * 1. @Configuration
 *    → Marks this class as a source of Spring bean definitions
 *
 * 2. @EnableAutoConfiguration
 *    → The magic of Spring Boot — scans classpath and auto-configures
 *      beans based on what JARs are present.
 *      Example: Sees postgresql + JPA on classpath → auto-configures
 *      DataSource, EntityManagerFactory, TransactionManager
 *
 * 3. @ComponentScan
 *    → Scans this package + all sub-packages for:
 *      @Component, @Service, @Repository, @Controller, @RestController
 *
 * WHY put this in the ROOT package?
 * → @ComponentScan scans from this class's package downward.
 *   If placed in a sub-package, beans in sibling packages won't be found.
 *   Always keep the main class at the ROOT of your package hierarchy.
 */
@SpringBootApplication
public class UserServiceApplication {

	public static void main(String[] args) {
		// SpringApplication.run():
		// 1. Creates ApplicationContext (the Spring IoC container)
		// 2. Registers all @Component beans
		// 3. Starts embedded Tomcat server
		// 4. Opens the configured port (8081)
		// 5. Registers shutdown hooks for graceful shutdown
		SpringApplication.run(UserServiceApplication.class, args);
	}
}
