package com.lc.importador.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseConfigTest {
    
    @Test
    void testDefaultConfiguration() {
        DatabaseConfig config = new DatabaseConfig();
        
        assertNotNull(config.getEngine());
        assertNotNull(config.getHost());
        assertNotNull(config.getDatabase());
        assertEquals(DatabaseEngine.MYSQL, config.getEngine());
        assertEquals("localhost", config.getHost());
    }
    
    @Test
    void testMySQLConfig() {
        DatabaseConfig config = new DatabaseConfig();
        config.setEngine(DatabaseEngine.MYSQL);
        config.setHost("localhost");
        config.setPort(3306);
        config.setDatabase("test_db");
        config.setUsername("testuser");
        config.setPassword("testpass");
        
        String jdbcUrl = config.getJdbcUrl();
        assertTrue(jdbcUrl.contains("jdbc:mysql://"));
        assertTrue(jdbcUrl.contains("localhost:3306"));
        assertTrue(jdbcUrl.contains("test_db"));
        assertEquals("com.mysql.cj.jdbc.Driver", config.getDriverClass());
    }
    
    @Test
    void testPostgreSQLConfig() {
        DatabaseConfig config = new DatabaseConfig();
        config.setEngine(DatabaseEngine.POSTGRESQL);
        config.setHost("localhost");
        config.setPort(5432);
        config.setDatabase("test_db");
        
        String jdbcUrl = config.getJdbcUrl();
        assertTrue(jdbcUrl.contains("jdbc:postgresql://"));
        assertEquals("org.postgresql.Driver", config.getDriverClass());
    }
    
    @Test
    void testEngineChange() {
        DatabaseConfig config = new DatabaseConfig();
        config.setEngine(DatabaseEngine.POSTGRESQL);
        
        assertEquals(DatabaseEngine.POSTGRESQL, config.getEngine());
        assertEquals(5432, config.getPort()); // Default PostgreSQL port
    }
    
    @Test
    void testEquality() {
        DatabaseConfig config1 = new DatabaseConfig();
        config1.setEngine(DatabaseEngine.MYSQL);
        config1.setHost("localhost");
        config1.setPort(3306);
        config1.setDatabase("test_db");
        config1.setUsername("user");
        
        DatabaseConfig config2 = new DatabaseConfig();
        config2.setEngine(DatabaseEngine.MYSQL);
        config2.setHost("localhost");
        config2.setPort(3306);
        config2.setDatabase("test_db");
        config2.setUsername("user");
        
        assertEquals(config1, config2);
        assertEquals(config1.hashCode(), config2.hashCode());
    }
}
