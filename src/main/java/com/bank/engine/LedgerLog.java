package com.bank.engine;

import java.sql.Timestamp; //  Correct package path

public class LedgerLog {
    private int logId;
    private String transactionId;
    private int fromAccount;
    private int toAccount;
    private double amount;
    private String status;
    private String timestamp;

    public LedgerLog(int logId, String transactionId, int fromAccount, int toAccount, double amount, String status, String timestamp) {
        this.logId = logId;
        this.transactionId = transactionId;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.status = status;
        this.timestamp = timestamp;
    }

    // Getters (Required by JSP Expression Language to read properties)
    public int getLogId() { return logId; }
    public String getTransactionId() { return transactionId; }
    public int getFromAccount() { return fromAccount; }
    public int getToAccount() { return toAccount; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getTimestamp() { return timestamp; }
}