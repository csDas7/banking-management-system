package main.java.com.banking.model;


public enum TransactionType {
    DEPOSIT("Deposit", "Money deposited into account"),
    WITHDRAWAL("Withdrawal", "Money withdrawn from account"),
    TRANSFER("Transfer", "Money transferred to another account");
    
    private final String displayName;
    private final String description;
    
    TransactionType(String displayName, String description) {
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
