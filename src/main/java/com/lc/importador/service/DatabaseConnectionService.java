package com.lc.importador.service;

import com.lc.importador.model.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Servicio de conexión a base de datos usando HikariCP
 */
public class DatabaseConnectionService {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnectionService.class);
    
    private HikariDataSource dataSource;
    private DatabaseConfig currentConfig;
    
    /**
     * Prueba la conexión a la base de datos
     */
    public boolean testConnection(DatabaseConfig config) {
        logger.info("Probando conexión a: {}", config.getJdbcUrl());
        
        try {
            Class.forName(config.getDriverClass());
        } catch (ClassNotFoundException e) {
            logger.error("Driver no encontrado: {}", config.getDriverClass(), e);
            return false;
        }
        
        try (Connection conn = java.sql.DriverManager.getConnection(
                config.getJdbcUrl(),
                config.getUsername(),
                config.getPassword())) {
            
            boolean valid = conn.isValid(5);
            if (valid) {
                logger.info("Conexión exitosa a {}", config.getEngine());
            } else {
                logger.warn("Conexión no válida");
            }
            return valid;
            
        } catch (SQLException e) {
            logger.error("Error al probar conexión", e);
            return false;
        }
    }
    
    /**
     * Inicializa el pool de conexiones
     */
    public void initializePool(DatabaseConfig config) throws SQLException {
        logger.info("Inicializando pool de conexiones");
        
        // Cerrar pool anterior si existe
        closePool();
        
        try {
            Class.forName(config.getDriverClass());
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver no encontrado: " + config.getDriverClass(), e);
        }
        
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.getJdbcUrl());
        hikariConfig.setUsername(config.getUsername());
        hikariConfig.setPassword(config.getPassword());
        hikariConfig.setDriverClassName(config.getDriverClass());
        
        // Configuración del pool
        hikariConfig.setMaximumPoolSize(10);
        hikariConfig.setMinimumIdle(2);
        hikariConfig.setConnectionTimeout(30000);
        hikariConfig.setIdleTimeout(600000);
        hikariConfig.setMaxLifetime(1800000);
        
        // Propiedades específicas
        hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
        hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
        hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        
        try {
            dataSource = new HikariDataSource(hikariConfig);
            currentConfig = config;
            logger.info("Pool de conexiones inicializado correctamente");
        } catch (Exception e) {
            logger.error("Error al inicializar pool", e);
            throw new SQLException("No se pudo inicializar el pool de conexiones", e);
        }
    }
    
    /**
     * Obtiene una conexión del pool
     */
    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Pool de conexiones no inicializado");
        }
        return dataSource.getConnection();
    }
    
    /**
     * Cierra el pool de conexiones
     */
    public void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("Cerrando pool de conexiones");
            dataSource.close();
            dataSource = null;
            currentConfig = null;
        }
    }
    
    /**
     * Verifica si el pool está activo
     */
    public boolean isPoolActive() {
        return dataSource != null && !dataSource.isClosed();
    }
    
    /**
     * Obtiene la configuración actual
     */
    public DatabaseConfig getCurrentConfig() {
        return currentConfig;
    }
}
