package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.database.AccountDAO;
import com.banking.database.DBConnection;
import com.banking.database.TransactionDAO;
import com.banking.exception.DataAccessException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Transaction;

public class TransactionOperations {
	private final AccountDAO accountDAO;
	private final TransactionDAO transactionDAO;
	private static final Logger logger = LoggerFactory.getLogger(TransactionOperations.class);


	public TransactionOperations(AccountDAO accountDAO, TransactionDAO transactionDAO) {
		this.accountDAO = accountDAO;
		this.transactionDAO = transactionDAO;
	}
	
	public void insertTransaction(Transaction transaction, Connection conn) throws DataAccessException {
		transactionDAO.insertTransaction(conn, transaction);
	}
	
	public void insertTransaction(long accountNumber, String transactionType, BigDecimal amount, String transactionReference, LocalDateTime transactionDate) throws DataAccessException {
		Transaction transaction = new Transaction(accountNumber, transactionType, amount, transactionReference, transactionDate);
		try (Connection conn = DBConnection.getConnection()){
			transactionDAO.insertTransaction(conn, transaction);
		} catch (SQLException e) {
			logger.error("Could not insert transaction {}", transaction, e);
			throw new DataAccessException("Database Error while recording transaction", e);
		}
	}
	
	public void depositTransaction(Account account, BigDecimal amount, Connection conn) throws DataAccessException {
		String transaction = "DEPOSIT";
		String reference = String.format("DEP-%d-%s",
				account.getAccountNumber(),
		        amount.toPlainString());
		LocalDateTime transactionDate = LocalDateTime.now();
		this.insertTransaction(new Transaction(account.getAccountNumber(), transaction, amount, reference, transactionDate), conn);
	}
	
	public void withdrawTransaction(Account account, BigDecimal amount, Connection conn) throws DataAccessException {
		String transaction = "WITHDRAWAL";
		String reference = String.format("WIT-%d-%s",
				account.getAccountNumber(),
		        amount.toPlainString());
		LocalDateTime transactionDate = LocalDateTime.now();
		this.insertTransaction(new Transaction(account.getAccountNumber(), transaction, amount, reference, transactionDate), conn);
	}
	
	public void transferTransaction(Account fromAccount, Account toAccount, BigDecimal amount, Connection conn) throws DataAccessException {
		String transactionType = "TRANSFER";
		String reference = String.format("TRA-%d-%s-%d",
				fromAccount.getAccountNumber(),
		        amount.toPlainString(),
		        toAccount.getAccountNumber());
		LocalDateTime transactionDate = LocalDateTime.now();
		Transaction fromTransaction = new Transaction(fromAccount.getAccountNumber(), transactionType, amount.negate(), reference, transactionDate);
		Transaction toTransaction = new Transaction(toAccount.getAccountNumber(), transactionType, amount, reference, transactionDate);
		this.insertTransaction(fromTransaction, conn);
		this.insertTransaction(toTransaction, conn);
	}
	
	public List<Transaction> viewTransactions(long accountNumber) throws InvalidAccountException, DataAccessException {
		if (accountNumber <= 0) {
			throw new InvalidAccountException("Account number cannot be less than or equal to zero");
		}
		
		accountDAO.getAccount(accountNumber);
		return transactionDAO.getTransactions(accountNumber);
	}
	
	// Lambda expressions: keep only the records that match the filter (e.g. t -> "DEPOSIT".equals(t.getTransactionType()))
	public List<Transaction> filterTransactions(List<Transaction> transactions, Predicate<Transaction> filter) {
		return transactions.stream()
				.filter(filter)
				.collect(Collectors.toList());
	}

	// Overload: the account's history filtered by type ("ALL", "DEPOSIT", "WITHDRAWAL" or "TRANSFER")
	public List<Transaction> viewTransactions(long accountNumber, String transactionType)
			throws InvalidAccountException, DataAccessException {
		List<Transaction> transactions = this.viewTransactions(accountNumber);
		if ("ALL".equals(transactionType)) {
			return transactions;
		}
		// Lambda expression: keep only the records of the chosen type
		return filterTransactions(transactions, t -> transactionType.equals(t.getTransactionType()));
	}

	// Stream API: total amount per transaction type (DEPOSIT, WITHDRAWAL, TRANSFER).
	// Transfer amounts keep their sign, so the TRANSFER total is the net amount moved:
	// negative = more sent than received, positive = more received than sent.
	public Map<String, BigDecimal> getTransactionSummary(List<Transaction> transactions) {
		return transactions.stream()
				.collect(Collectors.groupingBy(
						Transaction::getTransactionType,
						TreeMap::new,
						Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
	}

	// Overload: summary of the whole history of one account
	public Map<String, BigDecimal> getTransactionSummary(long accountNumber) throws InvalidAccountException, DataAccessException {
		return getTransactionSummary(this.viewTransactions(accountNumber));
	}

	// Stream API: number of transactions per type
	public Map<String, Long> getTransactionCounts(List<Transaction> transactions) {
		return transactions.stream()
				.collect(Collectors.groupingBy(
						Transaction::getTransactionType,
						TreeMap::new,
						Collectors.counting()));
	}
}
