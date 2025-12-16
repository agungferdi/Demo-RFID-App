package com.example.uhf.tools;

import java.util.HashMap;
import java.util.Map;

/**
 * EPC to SKU Mapper
 * Converts 24-character EPC to readable SKU format
 * Format: [PRODUK-6][BRAND-6][COLOUR-6][UNIT-6]
 */
public class EpcToSkuMapper {

    // Mapping tables
    private static final Map<String, String> PRODUCT_MAP = new HashMap<>();
    private static final Map<String, String> BRAND_MAP = new HashMap<>();
    private static final Map<String, String> COLOUR_MAP = new HashMap<>();
    private static final Map<String, String> UNIT_MAP = new HashMap<>();

    static {
        // Product mapping (characters 1-6)
        PRODUCT_MAP.put("100000", "Laptop");
        PRODUCT_MAP.put("200000", "Router");
        PRODUCT_MAP.put("300000", "Switch");
        PRODUCT_MAP.put("400000", "Scanner");

        // Brand mapping (characters 7-12)
        BRAND_MAP.put("100000", "Apple");
        BRAND_MAP.put("200000", "Chainway");
        BRAND_MAP.put("300000", "Maipu");
        BRAND_MAP.put("400000", "Huawei");

        // Colour mapping (characters 13-18)
        COLOUR_MAP.put("100000", "Black");
        COLOUR_MAP.put("200000", "Grey");
        COLOUR_MAP.put("300000", "White");
        COLOUR_MAP.put("400000", "Blue");

        // Unit mapping (characters 19-24)
        UNIT_MAP.put("100000", "1");
        UNIT_MAP.put("200000", "2");
        UNIT_MAP.put("300000", "3");
        UNIT_MAP.put("400000", "4");
    }

    /**
     * Convert EPC to readable SKU
     * @param epc 24-character EPC code
     * @return SKU in format "Product Brand Colour Unit" or original EPC if parsing fails
     */
    public static String parseEpcToSku(String epc) {
        if (epc == null || epc.length() != 24) {
            return epc; // Return original if invalid format
        }

        try {
            // Extract parts (6 characters each)
            String productCode = epc.substring(0, 6);
            String brandCode = epc.substring(6, 12);
            String colourCode = epc.substring(12, 18);
            String unitCode = epc.substring(18, 24);

            // Map to readable values
            String product = PRODUCT_MAP.getOrDefault(productCode, productCode);
            String brand = BRAND_MAP.getOrDefault(brandCode, brandCode);
            String colour = COLOUR_MAP.getOrDefault(colourCode, colourCode);
            String unit = UNIT_MAP.getOrDefault(unitCode, unitCode);

            // Build SKU
            return product + " " + brand + " " + colour + " " + unit;
        } catch (Exception e) {
            // If parsing fails, return original EPC
            return epc;
        }
    }

    /**
     * Check if EPC format is valid
     * @param epc EPC code to validate
     * @return true if valid 24-character format
     */
    public static boolean isValidEpcFormat(String epc) {
        return epc != null && epc.length() == 24;
    }
}

