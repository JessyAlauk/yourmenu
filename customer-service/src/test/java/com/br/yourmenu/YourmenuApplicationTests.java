package com.br.yourmenu;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("integration")
class YourmenuApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Test
    void contextLoadsWithInMemoryH2() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            var metadata = connection.getMetaData();
            assertEquals("H2", metadata.getDatabaseProductName());
            assertTrue(metadata.getURL().startsWith("jdbc:h2:mem:yourmenu-"));
        }
    }
}
