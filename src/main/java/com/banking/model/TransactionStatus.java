package main.java.com.banking.model;


public enum TransactionStatus {
    PENDING("Pending", "Transaction is being processed"),
    COMPLETED("Completed", "Transaction completed successfully"),
    FAILED("Failed", "Transaction failed"),
    ROLLED_BACK("Rolled Back", "Transaction was rolled back");
    
    private final String displayName;
    private final String description;
    
    TransactionStatus(String displayName, String description) {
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