package com.aigc.metadata.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Configuration loader for AIGC metadata parameters
 */
public class ConfigLoader {
    private static final Logger logger = LoggerFactory.getLogger(ConfigLoader.class);
    
    private static final String CONFIG_FILE_NAME = "application.properties";
    
    // Configuration keys
    private static final String KEY_CONTENT_PRODUCER = "aigc.content.producer";
    private static final String KEY_CONTENT_PROPAGATOR = "aigc.content.propagator";
    private static final String KEY_PRODUCE_ID_PREFIX = "aigc.produce.id.prefix";
    private static final String KEY_PROPAGATE_ID_PREFIX = "aigc.propagate.id.prefix";
    
    // Default values
    private static final String DEFAULT_CONTENT_PRODUCER = "156520100000016BDWXYY0400000000";
    private static final String DEFAULT_CONTENT_PROPAGATOR = "156110100000057WMWB0300000000";
    private static final String DEFAULT_PRODUCE_ID_PREFIX = "aigc_gen";
    private static final String DEFAULT_PROPAGATE_ID_PREFIX = "aigc_prop";
    
    private Properties properties;
    
    public ConfigLoader() {
        this.properties = new Properties();
        loadConfig();
    }
    
    /**
     * Load configuration from application.properties
     * Priority: 1. Current directory 2. Classpath 3. Default values
     */
    private void loadConfig() {
        boolean loaded = false;
        
        // Try to load from current directory
        File configFile = new File(CONFIG_FILE_NAME);
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile);
                 InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
                properties.load(reader);
                logger.info("Loaded configuration from: {}", configFile.getAbsolutePath());
                loaded = true;
            } catch (IOException e) {
                logger.warn("Failed to load config from file: {}", configFile.getAbsolutePath(), e);
            }
        }
        
        // Try to load from classpath if not loaded
        if (!loaded) {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE_NAME)) {
                if (is != null) {
                    InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
                    properties.load(reader);
                    logger.info("Loaded configuration from classpath");
                    loaded = true;
                }
            } catch (IOException e) {
                logger.warn("Failed to load config from classpath", e);
            }
        }
        
        if (!loaded) {
            logger.info("No configuration file found, using default values");
        }
    }
    
    public String getContentProducer() {
        return properties.getProperty(KEY_CONTENT_PRODUCER, DEFAULT_CONTENT_PRODUCER);
    }
    
    public String getContentPropagator() {
        return properties.getProperty(KEY_CONTENT_PROPAGATOR, DEFAULT_CONTENT_PROPAGATOR);
    }
    
    public String getProduceIdPrefix() {
        return properties.getProperty(KEY_PRODUCE_ID_PREFIX, DEFAULT_PRODUCE_ID_PREFIX);
    }
    
    public String getPropagateIdPrefix() {
        return properties.getProperty(KEY_PROPAGATE_ID_PREFIX, DEFAULT_PROPAGATE_ID_PREFIX);
    }
    
    /**
     * Display current configuration
     */
    public void printConfig() {
        logger.info("Current Configuration:");
        logger.info("  ContentProducer: {}", getContentProducer());
        logger.info("  ContentPropagator: {}", getContentPropagator());
        logger.info("  ProduceID Prefix: {}", getProduceIdPrefix());
        logger.info("  PropagateID Prefix: {}", getPropagateIdPrefix());
    }
}
