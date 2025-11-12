package main.java.com.banking.model;

/**
 * Enum representing different types of bank accounts
 */
public enum AccountType {
    SAVINGS("Savings Account", "Standard savings account with interest"),
    CURRENT("Current Account", "Account for business transactions"),
    FIXED_DEPOSIT("Fixed Deposit", "Fixed deposit account with locked period");
    
    private final String displayName;
    private final String description;
    
    AccountType(String displayName, String description) {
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