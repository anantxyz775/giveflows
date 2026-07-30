package com.giveflow.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Turns on @CreatedDate / @LastModifiedDate handling declared in BaseEntity.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
