package com.banking.utility;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.banking.operations.BankingOperations;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.DuplicateEmailException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Transaction;

public class BankingMenu {
	InputUtility input;
	BankingOperations bankOps = new BankingOperations();

	public BankingMenu(Scanner sc) {
		this.input = new InputUtility(sc);
	}

	public void printMenu() {
		System.out.print(
				"====================================\n"
			+ 	"    BANKING MANAGEMENT SYSTEM\n"
			+ 	"====================================\n"
			+ 	"\n"
			+ 	"1. Create Customer\n"
			+ 	"2. Create Bank Account\n"
			+ 	"3. View Customer Details\n"
			+ 	"4. Deposit Money\n"
			+ 	"5. Withdraw Money\n"
			+ 	"6. Check Account Balance\n"
			+ 	"7. Transfer Money\n"
			+ 	"8. View Transaction History\n"
			+ 	"9. Exit\n"
			+ 	"\n"
			+ 	"Please enter your choice:");
	
	}
	
	public void createCustomer() throws CustomerNotFoundException, DataAccessException, DuplicateEmailException {
		String name = input.getCustomerName();
		String email = input.getCustomerEmail();
		String phone = input.getCustomerNumber();
		int customerID = bankOps.createCustomer(name, email, phone);
		System.out.println("Customer has be successfully created with customer ID: " + customerID + " !");
	}
	
	public void createAccount() throws DataAccessException, CustomerNotFoundException {
		int customerID = input.getCustomerID();
		String accountType = input.getAccountType();
		long accountID = bankOps.createAccount(customerID, accountType);
		System.out.println(accountType + " Account successfully created with ID: " + accountID);
	}

	public void viewCustomer() throws CustomerNotFoundException {
		int customerID = input.getCustomerID();
		System.out.println(bankOps.viewCustomer(customerID));
	}
	
	public void checkAccount() throws InvalidAccountException, DataAccessException {
		long accountID = input.getAccountNumber();
		System.out.println("Account: " + accountID + " " + bankOps.checkAccount(accountID) );
	}

	public void deposit() throws InvalidAccountException, DataAccessException, InvalidAmountException, SQLException {
		long accountID = input.getAccountNumber();
		System.out.println("Please enter the amount you would like to deposit: ");
		BigDecimal amount = input.getAmount();
		bankOps.depositAccount(accountID, amount);
		System.out.println("Deposit successful for account: " + accountID + " of amount: " + amount);
	}

	public void withdraw() throws InvalidAccountException, InsufficientBalanceException, DataAccessException, InvalidAmountException, SQLException {
		long accountID = input.getAccountNumber();
		System.out.println("Please enter the amount you would like to withdraw: ");
		BigDecimal amount = input.getAmount();
		bankOps.withdrawAccount(accountID, amount);
		System.out.println("Withdraw successful for account: " + accountID + " of amount: " + amount);
	}
	
	public void transfer() throws InvalidAccountException, InsufficientBalanceException, InvalidAmountException, DataAccessException, SQLException {
		long fromAccount = input.getAccountNumber("Please enter the account number to transfer from: ");
		long toAccount = input.getAccountNumber("Please enter the account number to transfer to: ");
		BigDecimal amount = input.getAmount("Please enter the amount to transfer: ");
		bankOps.transferAccount(fromAccount, toAccount, amount);
		System.out.println("Transaction successful between: " + fromAccount + " and " + toAccount + " amount: " + amount);
	}
	
	public void viewTransactions() throws InvalidAccountException, DataAccessException {
		long accountID = input.getAccountNumber();
		String transactionType = input.getTransactionType();
		List<Transaction> viewTransactions = bankOps.viewTransaction(accountID, transactionType);
		if (viewTransactions.isEmpty()) {
			System.out.println("No matching transactions for account: " + accountID);
			return;
		}
		for (Transaction transaction: viewTransactions) {
			System.out.println(transaction);
		}

		// Summaries calculated with the Stream API in TransactionOperations
		Map<String, BigDecimal> totals = bankOps.getTransactionSummary(viewTransactions);
		Map<String, Long> counts = bankOps.getTransactionCounts(viewTransactions);
		System.out.println("\nSummary (" + viewTransactions.size() + " transactions):");
		totals.forEach((type, total) -> System.out.println("  " + type + ": " + counts.get(type) + " transaction(s), total " + total));
	}
}
