package com.lc.importador.model;

/**
 * Tipos de datos SQL soportados
 */
public enum SqlDataType {
    BIGINT("BIGINT", "Número entero grande"),
    INTEGER("INTEGER", "Número entero"),
    DECIMAL("DECIMAL(15,2)", "Número decimal"),
    VARCHAR("VARCHAR(500)", "Texto variable"),
    TEXT("TEXT", "Texto largo"),
    DATE("DATE", "Fecha"),
    TIMESTAMP("TIMESTAMP", "Fecha y hora"),
    BOOLEAN("BOOLEAN", "Verdadero/Falso");
    
    private final String sqlType;
    private final String description;
    
    SqlDataType(String sqlType, String description) {
        this.sqlType = sqlType;
        this.description = description;
    }
    
    public String getSqlType() {
        return sqlType;
    }
    
    public String getSqlType(DatabaseEngine engine) {
        // Ajustar tipos específicos según el motor
        if (this == BOOLEAN) {
            return switch (engine) {
                case MYSQL, MARIADB -> "TINYINT(1)";
                case POSTGRESQL -> "BOOLEAN";
                case FIREBIRD -> "SMALLINT";
            };
        }
        
        if (this == TEXT) {
            return switch (engine) {
                case MYSQL, MARIADB -> "TEXT";
                case POSTGRESQL -> "TEXT";
                case FIREBIRD -> "BLOB SUB_TYPE TEXT";
            };
        }
        
        return sqlType;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return description + " (" + sqlType + ")";
    }
}
