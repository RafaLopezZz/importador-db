package com.lc.importador.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseEngineTest {
    
    @Test
    void testMySQLEngine() {
        DatabaseEngine engine = DatabaseEngine.MYSQL;
        
        assertEquals("MySQL", engine.getDisplayName());
        assertEquals("com.mysql.cj.jdbc.Driver", engine.getDriverClass());
        assertEquals(3306, engine.getDefaultPort());
        assertTrue(engine.getIdColumnType().contains("AUTO_INCREMENT"));
    }
    
    @Test
    void testPostgreSQLEngine() {
        DatabaseEngine engine = DatabaseEngine.POSTGRESQL;
        
        assertEquals("PostgreSQL", engine.getDisplayName());
        assertEquals("org.postgresql.Driver", engine.getDriverClass());
        assertEquals(5432, engine.getDefaultPort());
        assertTrue(engine.getIdColumnType().contains("BIGSERIAL"));
    }
    
    @Test
    void testMariaDBEngine() {
        DatabaseEngine engine = DatabaseEngine.MARIADB;
        
        assertEquals("MariaDB", engine.getDisplayName());
        assertEquals("org.mariadb.jdbc.Driver", engine.getDriverClass());
        assertEquals(3306, engine.getDefaultPort());
    }
    
    @Test
    void testFirebirdEngine() {
        DatabaseEngine engine = DatabaseEngine.FIREBIRD;
        
        assertEquals("Firebird", engine.getDisplayName());
        assertEquals("org.firebirdsql.jdbc.FBDriver", engine.getDriverClass());
        assertEquals(3050, engine.getDefaultPort());
    }
    
    @Test
    void testBuildUrl() {
        DatabaseEngine mysql = DatabaseEngine.MYSQL;
        String url = mysql.buildUrl("localhost", 3306, "test_db");
        
        assertTrue(url.contains("localhost"));
        assertTrue(url.contains("3306"));
        assertTrue(url.contains("test_db"));
    }
    
    @Test
    void testAutoIncrementSyntax() {
        assertEquals("AUTO_INCREMENT", DatabaseEngine.MYSQL.getAutoIncrementSyntax());
        assertEquals("AUTO_INCREMENT", DatabaseEngine.MARIADB.getAutoIncrementSyntax());
        assertEquals("", DatabaseEngine.POSTGRESQL.getAutoIncrementSyntax());
        assertEquals("", DatabaseEngine.FIREBIRD.getAutoIncrementSyntax());
    }
}
