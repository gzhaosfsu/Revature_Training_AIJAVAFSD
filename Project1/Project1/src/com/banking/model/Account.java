package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;

public class Account {

	private long accountNumber;
	private int customerID;
	private String accountType;
	private BigDecimal balance;
	private LocalDate createDate;
	
	public Account() {
		
	}
	
	public Account(long accountNumber, int customerID, String accountType, BigDecimal balance, LocalDate createDate) {
		this.accountNumber = accountNumber;
		this.customerID = customerID;
		this.accountType = accountType;
		this.balance = balance;
		this.createDate = createDate;
	}

	public long getAccountNumber() {
		return this.accountNumber;
	}

	public void setAccountNumber(long accountNumber) {
		this.accountNumber = accountNumber;
	}

	public int getCustomerID() {
		return this.customerID;
	}

	public void setCustomerID(int customerID) {
		this.customerID = customerID;
	}

	public String getAccountType() {
		return this.accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public BigDecimal getBalance() {
		return this.balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public LocalDate getCreateDate() {
		return this.createDate;
	}

	public void setCreateDate(LocalDate date) {
		this.createDate = date;
	}

	public void deposit(BigDecimal amount) throws InvalidAmountException {
		if (amount!= null && (amount.compareTo(BigDecimal.ZERO) > 0)) {
			this.balance = this.balance.add(amount);
		}
		else {
			throw new InvalidAmountException("Deposit amount must be greater than zero.");
		}
	}
	
	public boolean withdraw(BigDecimal amount) throws InsufficientBalanceException, InvalidAmountException {
		if (amount == null || (amount.compareTo(BigDecimal.ZERO) <= 0)) {
			throw new InvalidAmountException("Withdrawal amount must be a positive number");
		}
		if (amount.compareTo(this.balance) > 0) {
			throw new InsufficientBalanceException("You cannot withdraw: " + amount + " this exceeds the account balance of: " + this.getBalance());
		}
		
		this.balance = this.balance.subtract(amount);
		return true;
	}
	
	
	@Override
	public String toString() {
		return "Account (accountNumber: " + accountNumber + ", customerID: " + customerID + ", accountType: " + accountType
				+ ", balance: " + balance + ", createDate: " + createDate + ")";
	}
}
