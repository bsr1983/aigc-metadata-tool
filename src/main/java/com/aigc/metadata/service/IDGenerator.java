package com.aigc.metadata.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * ID generator for ProduceID and PropagateID
 * Format: [prefix]_[date]_[random_sequence]
 * Example: aigc_gen_20250129_a1b2c3d4
 */
public class IDGenerator {
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyyMMdd");
    
    /**
     * Generate ID with specified prefix
     * 
     * @param prefix ID prefix (e.g., "aigc_gen", "aigc_prop")
     * @return Generated ID in format: prefix_date_random
     */
    public static String generateID(String prefix) {
        String date = DATE_FORMAT.format(new Date());
        String random = generateRandomSequence();
        return String.format("%s_%s_%s", prefix, date, random);
    }
    
    /**
     * Generate random sequence using UUID
     * Takes first 8 characters of UUID (without hyphens)
     * 
     * @return 8-character random sequence
     */
    private static String generateRandomSequence() {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid.substring(0, 8);
    }
    
    /**
     * Generate ProduceID with specified prefix
     */
    public static String generateProduceID(String prefix) {
        return generateID(prefix);
    }
    
    /**
     * Generate PropagateID with specified prefix
     */
    public static String generatePropagateID(String prefix) {
        return generateID(prefix);
    }
}
