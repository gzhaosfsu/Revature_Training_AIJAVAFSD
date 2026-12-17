package com.banking.model;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;

public class SavingsAccount extends Account {
	private static final BigDecimal minBalance = new BigDecimal("100.00");
	
	public SavingsAccount(long accountNumber, int customerID, BigDecimal balance, LocalDate createDate) {
		super(accountNumber, customerID, "Savings", balance, createDate);
	}

	@Override
	public boolean withdraw(BigDecimal amount) throws InsufficientBalanceException, InvalidAmountException {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new InvalidAmountException("Withdrawal amount must be greater than zero.");
			}
		if (amount.compareTo(super.getBalance().subtract(minBalance)) > 0) {

			throw new InsufficientBalanceException("You cannot withdraw: " + amount 
					+ "\nSavings Accounts must maintain a balance of at least: " + minBalance 
					+ "\ncurrent account balance: " + this.getBalance());
		}
		super.setBalance(super.getBalance().subtract(amount));
		return true;
	}
}
