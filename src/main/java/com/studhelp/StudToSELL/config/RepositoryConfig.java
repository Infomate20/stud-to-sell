package com.studhelp.StudToSELL.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.studToSELL.repository")
public class RepositoryConfig {
    // Configuration additionnelle si nécessaire
}
