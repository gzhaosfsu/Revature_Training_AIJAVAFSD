package com.banking.model;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CurrentAccount extends Account {
	private static final BigDecimal interestRate = new BigDecimal("0.05");

	public CurrentAccount(long accountNumber, int customerID, BigDecimal balance, LocalDate createDate) {
		super(accountNumber, customerID, "Current", balance, createDate);
	}
	
	public BigDecimal calculateInterestPayment() {
		return this.getBalance().multiply(interestRate);
	}
}
