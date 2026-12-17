package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
	private long transactionID;
	private long accountNumber;
	private String transactionType;
	private BigDecimal amount;
	private String transactionReference;
	private LocalDateTime transactionDate;

	public Transaction(long transactionID, long accountNumber, String transactionType, BigDecimal amount, String transactionReference, LocalDateTime transactionDate) {
		this.transactionID = transactionID;
		this.accountNumber = accountNumber;
		this.transactionType = transactionType;
		this.amount = amount;
		this.transactionReference = transactionReference;
		this.transactionDate = transactionDate;
	}

	public Transaction(long accountNumber, String transactionType, BigDecimal amount, String transactionReference, LocalDateTime transactionDate) {
		this.accountNumber = accountNumber;
		this.transactionType = transactionType;
		this.amount = amount;
		this.transactionReference = transactionReference;
		this.transactionDate = transactionDate;
	}


	public Transaction() {
	}

	public long getTransactionID() {
		return transactionID;
	}

	public void setTransactionID(long transactionID) {
		this.transactionID = transactionID;
	}

	public long getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(long accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(String transactionType) {
		this.transactionType = transactionType;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getTransactionReference() {
		return transactionReference;
	}

	public void setTransactionReference(String transactionReference) {
		this.transactionReference = transactionReference;
	}

	public LocalDateTime getTransactionDate() {
		return transactionDate;
	}

	public void setTransactionDate(LocalDateTime transactionDate) {
		this.transactionDate = transactionDate;
	}

	@Override
	public String toString() {
		return "Transaction: \n transactionID:" + transactionID + "\naccountNumber:" + accountNumber + "\ntransactionType:"
				+ transactionType + "\namount:" + amount + "\ntransactionReference:" + transactionReference
				+ "\ntransactionDate:" + transactionDate;
	}
	
	
}
