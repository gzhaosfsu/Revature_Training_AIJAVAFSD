package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.database.AccountDAO;
import com.banking.database.DBConnection;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.Customer;


public class AccountOperations {
	private final CustomerOperations customerOperations;
	private final TransactionOperations transactionOperations;
	private final AccountDAO accountDAO;
	private static final Logger logger = LoggerFactory.getLogger(AccountOperations.class);

	
	public AccountOperations(CustomerOperations customerOperations, TransactionOperations transactionOperations, AccountDAO accountDAO) {
		this.customerOperations = customerOperations;
		this.transactionOperations = transactionOperations;
		this.accountDAO = accountDAO;
	}
	
	public long createAccount(int customerID, String accountType) throws CustomerNotFoundException, DataAccessException {
		Customer customer = customerOperations.viewCustomer(customerID);
		return accountDAO.createAccount(customer, accountType);
	}


	public void depositAccount(long accountID, BigDecimal amount) throws InvalidAccountException, DataAccessException, InvalidAmountException {
		try (Connection conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			try {
				Account account = accountDAO.getAccount(accountID, conn);
				account.deposit(amount);
				accountDAO.updateAccount(account, conn);
				transactionOperations.depositTransaction(account, amount, conn);
				conn.commit();
				logger.info("{} successfully deposited {}", account, amount);
			}
			catch (Exception e) {
				conn.rollback();
				throw e;
			}
		}
		catch (SQLException e) {
			logger.error("Could not deposit into account {}", accountID, e);
			throw new DataAccessException("Database error during deposit", e);
		}
	}
	
	public void withdrawAccount(long accountID, BigDecimal amount) throws InvalidAccountException, DataAccessException, InsufficientBalanceException, InvalidAmountException {
		try (Connection conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			try {
				Account account = accountDAO.getAccount(accountID, conn);
				account.withdraw(amount);
				accountDAO.updateAccount(account, conn);
				transactionOperations.withdrawTransaction(account, amount, conn);
				conn.commit();
				logger.info("{} successfully withdrew {}", account, amount);
			}
			catch (Exception e) {
				conn.rollback();
				throw e;
			}
		}
		catch (SQLException e) {
			logger.error("Could not withdraw from account {}", accountID, e);
			throw new DataAccessException("Database error during withdrawal", e);
		}
	}
	
	public Account checkAccount(long accountID) throws InvalidAccountException, DataAccessException {
		Account account = accountDAO.getAccount(accountID);
		logger.info("Account {} successfully retrieve from database", account);
		return account;
	}
	
	public void transferAccount(long fromAccountID, long toAccountID, BigDecimal amount) 
			throws InvalidAccountException, InvalidAmountException, InsufficientBalanceException, DataAccessException, SQLException {
		if (fromAccountID == toAccountID) {
			logger.warn("Account {} attempted transfer to itself", fromAccountID);
			throw new InvalidAccountException("Cannot transfer to the same account.");
		}
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			logger.warn("Negative transfer attempted");
	        throw new InvalidAmountException("Transfer amount must be positive.");
	    }
		
		try (Connection conn = DBConnection.getConnection()) {
			conn.setAutoCommit(false);
			// 1.a Verify the source account
			Account fromAccount = accountDAO.getAccount(fromAccountID, conn);
			// 1.b Verify the destination account
			Account toAccount = accountDAO.getAccount(toAccountID, conn);
			fromAccount.withdraw(amount);
			try {
				accountDAO.transferAccount(fromAccount, toAccount, amount, conn);
				transactionOperations.transferTransaction(fromAccount, toAccount, amount, conn);
				logger.info("Transfer successfully completed");
				conn.commit();
			}
			catch (Exception e) {
				logger.error("Could not complete transfer between {} and {}", fromAccountID, toAccountID, e);
	            conn.rollback();
	            throw e;
	        }
		}
		catch (SQLException e) {
			logger.error("Could not complete transfer between {} and {}", fromAccountID, toAccountID, e);
			throw new DataAccessException("Database error during transfer", e);
			}
		}
}
