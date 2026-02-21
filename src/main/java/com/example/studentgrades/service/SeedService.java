package com.example.studentgrades.service;

import javax.sql.DataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;

@Service
public class SeedService {

    private final DataSource dataSource;

    public SeedService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void run() {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.addScript(new ClassPathResource("data.sql"));
        populator.execute(dataSource);
    }
}
