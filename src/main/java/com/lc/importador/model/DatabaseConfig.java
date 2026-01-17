package com.lc.importador.model;

import java.util.Objects;

/**
 * Configuración de conexión a base de datos
 */
public class DatabaseConfig {

    private DatabaseEngine engine;
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;
    private boolean useEncryption;

    public DatabaseConfig() {
        this.engine = DatabaseEngine.MYSQL;
        this.host = "localhost";
        this.port = 3306;
        this.database = "";
        this.username = "";
        this.password = "";
        this.useEncryption = false;
    }

    public DatabaseConfig(DatabaseEngine engine, String host, int port, String database, String username, String password) {
        this.engine = engine;
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
        this.useEncryption = false;
    }

    public String getJdbcUrl() {
        return engine.buildUrl(host, port, database);
    }

    public String getDriverClass() {
        return engine.getDriverClass();
    }

    // Getters y Setters
    public DatabaseEngine getEngine() {
        return engine;
    }

    public void setEngine(DatabaseEngine engine) {
        this.engine = engine;
        this.port = engine.getDefaultPort();
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isUseEncryption() {
        return useEncryption;
    }

    public void setUseEncryption(boolean useEncryption) {
        this.useEncryption = useEncryption;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DatabaseConfig that = (DatabaseConfig) o;
        return port == that.port
                && engine == that.engine
                && Objects.equals(host, that.host)
                && Objects.equals(database, that.database)
                && Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(engine, host, port, database, username);
    }

    @Override
    public String toString() {
        return "DatabaseConfig{"
                + "engine=" + engine
                + ", host='" + host + '\''
                + ", port=" + port
                + ", database='" + database + '\''
                + ", username='" + username + '\''
                + '}';
    }
}
