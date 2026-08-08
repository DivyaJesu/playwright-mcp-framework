package com.framework.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static ConfigManager instance;
    private final Properties properties;

    private ConfigManager() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new RuntimeException("config.properties not found in resources");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Unable to load configuration", e);
        }
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getAppUrl() {
        return getProperty("app.url");
    }

    public String getUsername() {
        return getProperty("ui.username");
    }

    public String getPassword() {
        return getProperty("ui.password");
    }

    public String getApiBaseUrl() {
        return getProperty("api.base.url");
    }

    public String getApiUsersEndpoint() {
        return getProperty("api.users.endpoint");
    }

    public String getApiAuthToken() {
        return getProperty("api.auth.token");
    }

    public String getSnowflakeAccount() {
        return getProperty("snowflake.account");
    }

    public String getSnowflakeUser() {
        return getProperty("snowflake.user");
    }

    public String getSnowflakePassword() {
        return getProperty("snowflake.password");
    }

    public String getSnowflakeWarehouse() {
        return getProperty("snowflake.warehouse");
    }

    public String getSnowflakeDatabase() {
        return getProperty("snowflake.database");
    }

    public String getSnowflakeSchema() {
        return getProperty("snowflake.schema");
    }

    public String getSnowflakeQuery() {
        return getProperty("snowflake.query");
    }

    public String getReportPath() {
        return getProperty("report.path");
    }

    public String getScreenshotPath() {
        return getProperty("screenshot.path");
    }

    public boolean isBrowserHeaded() {
        String val = getProperty("browser.headed");
        return val != null && (val.equalsIgnoreCase("true") || val.equalsIgnoreCase("yes") || val.equals("1"));
    }

    public String getBrowserChannel() {
        String val = getProperty("browser.channel");
        return val == null ? "" : val;
    }
}
