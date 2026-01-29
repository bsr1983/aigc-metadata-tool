package com.aigc.metadata;

import com.aigc.metadata.model.AIGCMetadata;
import com.aigc.metadata.service.ConfigLoader;
import com.aigc.metadata.service.IDGenerator;
import com.aigc.metadata.service.XMPService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * AIGC Metadata Tool - Command Line Interface
 * 
 * Add AIGC metadata to images according to GB 45438-2025 standard
 * 
 * Usage: java -jar aigc-metadata-tool.jar <image_path>
 */
public class AIGCMetadataTool {
    private static final Logger logger = LoggerFactory.getLogger(AIGCMetadataTool.class);
    
    public static void main(String[] args) {
        printBanner();
        
        // Check arguments
        if (args.length == 0) {
            printUsage();
            System.exit(1);
        }
        
        String imagePath = args[0];
        
        // Load configuration
        logger.info("Loading configuration...");
        ConfigLoader config = new ConfigLoader();
        config.printConfig();
        
        // Process image
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            logger.error("File not found: {}", imagePath);
            System.exit(1);
        }
        
        logger.info("Processing image: {}", imageFile.getAbsolutePath());
        
        // Create AIGC metadata
        AIGCMetadata metadata = new AIGCMetadata();
        metadata.setContentProducer(config.getContentProducer());
        metadata.setContentPropagator(config.getContentPropagator());
        metadata.setProduceID(IDGenerator.generateProduceID(config.getProduceIdPrefix()));
        metadata.setPropagateID(IDGenerator.generatePropagateID(config.getPropagateIdPrefix()));
        
        logger.info("Generated AIGC Metadata:");
        logger.info(metadata.toJson());
        
        // Write metadata to image
        XMPService xmpService = new XMPService();
        boolean success = xmpService.writeAIGCMetadata(imageFile, metadata);
        
        if (success) {
            logger.info("✓ Successfully added AIGC metadata to image");
            System.exit(0);
        } else {
            logger.error("✗ Failed to add AIGC metadata to image");
            System.exit(1);
        }
    }
    
    private static void printBanner() {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         AIGC Metadata Tool v1.0.1                          ║");
        System.out.println("║         GB 45438-2025 Compliance Tool                      ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java -jar aigc-metadata-tool.jar <image_path>");
        System.out.println();
        System.out.println("Example:");
        System.out.println("  java -jar aigc-metadata-tool.jar /path/to/image.jpg");
        System.out.println();
        System.out.println("Supported formats: JPEG, PNG");
        System.out.println();
        System.out.println("Configuration:");
        System.out.println("  Place 'application.properties' in the same directory as the JAR file");
        System.out.println("  or in the working directory.");
        System.out.println();
    }
}
