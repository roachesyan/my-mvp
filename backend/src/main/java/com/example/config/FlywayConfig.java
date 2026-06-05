package com.example.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.ClassicConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class FlywayConfig {

    @Bean
    public Flyway flyway(DataSource dataSource, FlywayProperties flywayProperties) {
        ClassicConfiguration config = new ClassicConfiguration();
        config.setDataSource(dataSource);
        config.setLocationsAsStrings(
                flywayProperties.getLocations().toArray(new String[0]));
        config.setBaselineOnMigrate(true);
        Flyway flyway = new Flyway(config);
        flyway.migrate();
        return flyway;
    }
}
