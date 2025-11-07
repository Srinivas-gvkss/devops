package com.gvkss.patil.ticket_service.enums;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Enumeration for ticket subcategories in the IT Support Ticketing System.
 * Defines the specific subcategories for each main category matching the mockup exactly.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public enum TicketSubcategory {
    
    // INFRASTRUCTURE subcategories
    LAPTOP("laptop", "Laptop/Desktop", TicketCategory.INFRASTRUCTURE),
    MONITOR("monitor", "Monitor", TicketCategory.INFRASTRUCTURE),
    PRINTER("printer", "Printer", TicketCategory.INFRASTRUCTURE),
    SCANNER("scanner", "Scanner", TicketCategory.INFRASTRUCTURE),
    OTHER_HARDWARE("other-hardware", "Other Hardware", TicketCategory.INFRASTRUCTURE),
    
    // APPLICATIONS subcategories
    TMS("tms", "TMS (Transport Management)", TicketCategory.APPLICATIONS),
    HRMS("hrms", "HRMS (Human Resources)", TicketCategory.APPLICATIONS),
    CLER_TAX("cler-tax", "CLER TAX", TicketCategory.APPLICATIONS),
    OTHER_APPS("other-apps", "Other Applications", TicketCategory.APPLICATIONS),
    
    // NETWORK subcategories
    SYSTEM_NETWORK("system-network", "System Network", TicketCategory.NETWORK),
    ISP("isp", "ISP Issues", TicketCategory.NETWORK),
    CONNECTIVITY("connectivity", "Connectivity Problems", TicketCategory.NETWORK),
    
    // SECURITY subcategories
    ACCESS_CONTROL("access-control", "Access Control", TicketCategory.SECURITY),
    SECURITY_BREACH("security-breach", "Security Breach", TicketCategory.SECURITY),
    DATA_SECURITY("data-security", "Data Security", TicketCategory.SECURITY),
    
    // SAP subcategories
    MM("mm", "MM (Materials Management)", TicketCategory.SAP),
    FICO("fico", "FICO (Financial)", TicketCategory.SAP),
    TECHNICAL("technical", "Technical Issues", TicketCategory.SAP),
    FUNCTIONAL("functional", "Functional Issues", TicketCategory.SAP);
    
    private final String value;
    private final String displayName;
    private final TicketCategory category;
    
    TicketSubcategory(String value, String displayName, TicketCategory category) {
        this.value = value;
        this.displayName = displayName;
        this.category = category;
    }
    
    /**
     * Get the value of the subcategory
     * 
     * @return The value
     */
    public String getValue() {
        return value;
    }
    
    /**
     * Get the display name of the subcategory
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get the category this subcategory belongs to
     * 
     * @return The category
     */
    public TicketCategory getCategory() {
        return category;
    }
    
    /**
     * Get all subcategories for a specific category
     * 
     * @param category The category
     * @return List of subcategories for the category
     */
    public static List<TicketSubcategory> getSubcategoriesForCategory(TicketCategory category) {
        return Arrays.stream(values())
                .filter(sub -> sub.getCategory() == category)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all subcategories grouped by category
     * 
     * @return Map of category to list of subcategories
     */
    public static Map<TicketCategory, List<TicketSubcategory>> getAllSubcategoriesByCategory() {
        return Arrays.stream(values())
                .collect(Collectors.groupingBy(TicketSubcategory::getCategory));
    }
    
    /**
     * Get subcategory by value
     * 
     * @param value The value to search for
     * @return The subcategory or null if not found
     */
    public static TicketSubcategory fromValue(String value) {
        return Arrays.stream(values())
                .filter(sub -> sub.getValue().equals(value))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get subcategory by value and category
     * 
     * @param value The value to search for
     * @param category The category to search in
     * @return The subcategory or null if not found
     */
    public static TicketSubcategory fromValueAndCategory(String value, TicketCategory category) {
        return Arrays.stream(values())
                .filter(sub -> sub.getValue().equals(value) && sub.getCategory() == category)
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Check if a subcategory value is valid for a category
     * 
     * @param value The subcategory value
     * @param category The category
     * @return true if valid, false otherwise
     */
    public static boolean isValidForCategory(String value, TicketCategory category) {
        return fromValueAndCategory(value, category) != null;
    }
    
    /**
     * Get all subcategory values for a category
     * 
     * @param category The category
     * @return List of subcategory values
     */
    public static List<String> getValuesForCategory(TicketCategory category) {
        return getSubcategoriesForCategory(category).stream()
                .map(TicketSubcategory::getValue)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all subcategory display names for a category
     * 
     * @param category The category
     * @return List of subcategory display names
     */
    public static List<String> getDisplayNamesForCategory(TicketCategory category) {
        return getSubcategoriesForCategory(category).stream()
                .map(TicketSubcategory::getDisplayName)
                .collect(Collectors.toList());
    }
}
