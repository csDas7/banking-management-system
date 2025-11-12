package main.java.com.banking.model;

/**
 * Enum representing account status
 */
public enum AccountStatus {
    ACTIVE("Active", "Account is active and operational"),
    INACTIVE("Inactive", "Account is temporarily inactive"),
    CLOSED("Closed", "Account has been closed");
    
    private final String displayName;
    private final String description;
    
    AccountStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
}