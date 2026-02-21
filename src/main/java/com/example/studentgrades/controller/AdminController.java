package com.example.studentgrades.controller;

import com.example.studentgrades.service.MigrationService;
import com.example.studentgrades.service.SeedService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final SeedService seedService;
    private final MigrationService migrationService;

    public AdminController(SeedService seedService, MigrationService migrationService) {
        this.seedService = seedService;
        this.migrationService = migrationService;
    }

    @PostMapping("/seed")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void seed() {
        seedService.run();
    }

    @PostMapping("/migrate-legacy")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void migrateLegacy(@RequestParam(required = false) String semester) {
        migrationService.backfillSemester(semester);
    }
}
