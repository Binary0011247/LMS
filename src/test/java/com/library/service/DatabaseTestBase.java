package com.library.service;

import com.library.util.DatabaseManager;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

abstract class DatabaseTestBase {
    @BeforeEach
    void createFreshDatabase() throws IOException {
        Path database = Files.createTempFile("library-test-", ".db");
        database.toFile().deleteOnExit();
        DatabaseManager.resetForTests(database);
    }
}
