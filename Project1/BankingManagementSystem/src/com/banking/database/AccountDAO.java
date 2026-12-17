package com.banking.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.exception.DataAccessException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;

public class AccountDAO {
	private static final Logger logger = LoggerFactory.getLogger(AccountDAO.class);
	
	private Account mapRowToAccount(ResultSet result) throws SQLException{
		long accountNumber = result.getLong("account_number");
		int customerID = result.getInt("customer_id");
	    String accountType = result.getString("account_type");
	    BigDecimal balance = result.getBigDecimal("balance");
	    LocalDate createDate = result.getDate("created_date").toLocalDate();
		
	    Account account;
	    if ("Savings".equalsIgnoreCase(accountType)) {
	    	account = new SavingsAccount(accountNumber, customerID, balance, createDate);
	    } else if ("Current".equalsIgnoreCase(accountType)) {
	        account = new CurrentAccount(accountNumber, customerID, balance, createDate);
	    } else {
		    account = new Account(accountNumber, customerID, accountType, balance, createDate);
	    }
	    logger.debug("Account successfully retrieved from the database {}", account);
	    return account;
	}
	
	public long createAccount(Customer customer, String accountType) throws DataAccessException {
		String sql = "INSERT INTO accounts (customer_id, account_type, created_date) VALUES (?, ?, ?)";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			statement.setInt(1, customer.getCustomerID());
			statement.setString(2, accountType); // Must be 'Savings' or 'Current'
			statement.setDate(3, Date.valueOf(LocalDate.now()));
			statement.executeUpdate();
			try (ResultSet rs = statement.getGeneratedKeys()) {
				if (rs.next()) {
					long accountID = rs.getLong(1);
					logger.info("Created {} account {} for customer {}", accountType, accountID, customer.getCustomerID());
					return accountID;
				}
			}
		} catch (SQLException e) {
			logger.error("SQL error creating {} account for customer {}", accountType, customer.getCustomerID(), e);
			throw new DataAccessException("Could not create new account", e);
		}
		logger.error("SQL error creating {} account for customer {}", accountType, customer.getCustomerID());
		throw new DataAccessException("Could not create new account");
	}
	
	public Account getAccount(long accountID) throws InvalidAccountException, DataAccessException {
		String sql = "SELECT account_number, customer_id, account_type, balance, created_date "
				+ "FROM accounts "
				+ "WHERE account_number = ?";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, accountID);
			
			try(ResultSet results = statement.executeQuery()) {
				if(results.next()) {
					Account account = mapRowToAccount(results);
					return account;
				}
			}
			logger.error("Could not retrieve account {}", accountID);
			throw new InvalidAccountException("Account not found: " + accountID);	
		}
		catch (SQLException e) {
			logger.error("SQL error getting account: {}", accountID, e);
			throw new DataAccessException("Could not fetch account for Account: " + accountID, e);
		}
	}
	
	public Account getAccount(long accountID, Connection conn) throws InvalidAccountException, DataAccessException{
		String sql = "SELECT account_number, customer_id, account_type, balance, created_date "
				+ "FROM accounts "
				+ "WHERE account_number = ?";
		
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, accountID);
			
			try(ResultSet results = statement.executeQuery()) {
				if(results.next()) {
					Account account = mapRowToAccount(results);
					return account;
				}
			}
			logger.error("Could not retrieve account {}", accountID);
			throw new InvalidAccountException("Account not found: " + accountID);	
		}
		catch (SQLException e) {
			logger.error("SQL error getting account: {}", accountID, e);
			throw new DataAccessException("Could not fetch account for Account: " + accountID);
		}
	}
	
	public void updateAccount(Account account, Connection conn) throws DataAccessException, InvalidAccountException {
		String sql = "UPDATE accounts "
				+ "SET balance = ? "
				+ "WHERE account_number = ?";
		try (PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setBigDecimal(1, account.getBalance());
			statement.setLong(2, account.getAccountNumber());
			
			int rowsAffected = statement.executeUpdate();
			if (rowsAffected == 0) {
				logger.error("Could not update account {}", account.getAccountNumber());
				throw new InvalidAccountException("Could not find the account: " + account.getAccountNumber());
			}
		}
		catch (SQLException e) {
			logger.error("Could not update account {}", account.getAccountNumber(), e);
			throw new DataAccessException("Could not update the balance of: " + account.getAccountNumber(), e);
		}
	}
	
	public void transferAccount(Account fromAccount, Account toAccount, BigDecimal amount, Connection conn) throws InvalidAccountException, InvalidAmountException, InsufficientBalanceException, DataAccessException, SQLException {
		String debitSQL = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
		String creditSQL = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";	
		
		try {
			// Debit the source account
			try (PreparedStatement debitStatement = conn.prepareStatement(debitSQL)) {
				debitStatement.setBigDecimal(1, amount);
				debitStatement.setLong(2, fromAccount.getAccountNumber());
				if (debitStatement.executeUpdate() == 0) {
					logger.error("Could not retrieve account {}", fromAccount.getAccountNumber());
					throw new InvalidAccountException("Source account not found: " + fromAccount.getAccountNumber());
				}
			}

			// Credit destination account
			try (PreparedStatement creditStatement = conn.prepareStatement(creditSQL)) {
				creditStatement.setBigDecimal(1, amount);
				creditStatement.setLong(2, toAccount.getAccountNumber());
				if (creditStatement.executeUpdate() == 0) {
					logger.error("Could not retrieve account {}", toAccount.getAccountNumber());
					throw new InvalidAccountException("Destination account not found: " + toAccount.getAccountNumber());
				}
			}	
		} catch (SQLException e) {
			logger.error("Could not complete transfer between {} and {} ", fromAccount.getAccountNumber(), toAccount.getAccountNumber(), e);
			throw new DataAccessException("Transfer failed from " + fromAccount.getAccountNumber() + " to " + toAccount.getAccountNumber(), e);
		}
	}
}
