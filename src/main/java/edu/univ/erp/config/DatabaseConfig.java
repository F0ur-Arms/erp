package edu.univ.erp.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages database connections for both Auth DB and ERP DB
 */
public class DatabaseConfig {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    
    private static HikariDataSource authDataSource;
    private static HikariDataSource erpDataSource;
    private static volatile boolean initialized = false;
    private static final Object initLock = new Object();

    public static void initialize() throws SQLException {
        if (!initialized) {
            synchronized (initLock) {
                if (!initialized) {
                    try {
                        loadConfig();
                        initialized = true;
                        logger.info("Database connections initialized successfully");
                    } catch (Exception e) {
                        logger.error("Failed to initialize database connections", e);
                        throw new SQLException("Failed to initialize database connections: " + e.getMessage(), e);
                    }
                }
            }
        }
    }

    private static void ensureInitialized() throws SQLException {
        if (!initialized) {
            initialize();
        }
    }

    private static void loadConfig() throws Exception {
        Properties props = new Properties();
        try {
            var inputStream = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties");
            if (inputStream != null) {
                props.load(inputStream);
                inputStream.close();
            } else {
                logger.warn("db.properties not found, using defaults");
                // Use defaults
                props.setProperty("auth.db.url", "jdbc:mysql://localhost:3306/univ_auth?useSSL=false&serverTimezone=UTC");
                props.setProperty("auth.db.user", "root");
                props.setProperty("auth.db.password", "password");
                
                props.setProperty("erp.db.url", "jdbc:mysql://localhost:3306/univ_erp?useSSL=false&serverTimezone=UTC");
                props.setProperty("erp.db.user", "root");
                props.setProperty("erp.db.password", "password");
            }
        } catch (Exception e) {
            logger.warn("Error loading db.properties, using defaults", e);
            // Use defaults
            props.setProperty("auth.db.url", "jdbc:mysql://localhost:3306/univ_auth?useSSL=false&serverTimezone=UTC");
            props.setProperty("auth.db.user", "root");
            props.setProperty("auth.db.password", "password");
            
            props.setProperty("erp.db.url", "jdbc:mysql://localhost:3306/univ_erp?useSSL=false&serverTimezone=UTC");
            props.setProperty("erp.db.user", "root");
            props.setProperty("erp.db.password", "password");
        }

        // Auth DB Connection Pool
        HikariConfig authConfig = new HikariConfig();
        authConfig.setJdbcUrl(props.getProperty("auth.db.url", "jdbc:mysql://localhost:3306/univ_auth?useSSL=false&serverTimezone=UTC"));
        authConfig.setUsername(props.getProperty("auth.db.user", "root"));
        authConfig.setPassword(props.getProperty("auth.db.password", "password"));
        authConfig.setMaximumPoolSize(5);
        authConfig.setMinimumIdle(2);
        authConfig.setConnectionTimeout(30000);
        authConfig.setInitializationFailTimeout(-1); // Don't fail fast on startup
        authDataSource = new HikariDataSource(authConfig);

        // ERP DB Connection Pool
        HikariConfig erpConfig = new HikariConfig();
        erpConfig.setJdbcUrl(props.getProperty("erp.db.url", "jdbc:mysql://localhost:3306/univ_erp?useSSL=false&serverTimezone=UTC"));
        erpConfig.setUsername(props.getProperty("erp.db.user", "root"));
        erpConfig.setPassword(props.getProperty("erp.db.password", "password"));
        erpConfig.setMaximumPoolSize(10);
        erpConfig.setMinimumIdle(3);
        erpConfig.setConnectionTimeout(30000);
        erpConfig.setInitializationFailTimeout(-1); // Don't fail fast on startup
        erpDataSource = new HikariDataSource(erpConfig);
    }

    public static Connection getAuthConnection() throws SQLException {
        ensureInitialized();
        if (authDataSource == null) {
            throw new SQLException("Auth database connection pool not initialized. Please check your database configuration and ensure MySQL is running.");
        }
        return authDataSource.getConnection();
    }

    public static Connection getErpConnection() throws SQLException {
        ensureInitialized();
        if (erpDataSource == null) {
            throw new SQLException("ERP database connection pool not initialized. Please check your database configuration and ensure MySQL is running.");
        }
        return erpDataSource.getConnection();
    }

    public static void closeAll() {
        if (authDataSource != null) {
            authDataSource.close();
        }
        if (erpDataSource != null) {
            erpDataSource.close();
        }
    }
}

