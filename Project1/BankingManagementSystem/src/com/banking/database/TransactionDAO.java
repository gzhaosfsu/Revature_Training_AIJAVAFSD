package com.banking.database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.exception.DataAccessException;
import com.banking.model.Transaction;

public class TransactionDAO {
	private static final Logger logger = LoggerFactory.getLogger(TransactionDAO.class);

	private Transaction mapRowToTransaction(ResultSet result) throws SQLException{
		Transaction transaction = new Transaction();
		transaction.setTransactionID(result.getLong("transaction_id"));
		transaction.setAccountNumber(result.getLong("account_number"));
		transaction.setTransactionType(result.getString("transaction_type"));
		transaction.setAmount(result.getBigDecimal("amount"));
		transaction.setTransactionReference(result.getString("transaction_reference"));
		transaction.setTransactionDate(result.getTimestamp("transaction_date").toLocalDateTime());
		
		logger.info("Transaction retrieved Successfully: {}", transaction);
		return transaction;
	}
	
	// Accepts Connection so TransactionOperation can control commit/roll back
    public void insertTransaction(Connection conn, Transaction transaction) throws DataAccessException {
        String sql = "INSERT INTO transactions (account_number, transaction_type, amount, "
                   + "transaction_reference, transaction_date) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = conn.prepareStatement(sql)) {
        	statement.setLong(1, transaction.getAccountNumber());
        	statement.setString(2, transaction.getTransactionType());
        	statement.setBigDecimal(3, transaction.getAmount());
        	statement.setString(4, transaction.getTransactionReference());
        	statement.setTimestamp(5, java.sql.Timestamp.valueOf(transaction.getTransactionDate()));
        	statement.executeUpdate();
        } catch (SQLException e) {
        	logger.error("Failed to save transaction: {}", transaction, e);
            throw new DataAccessException("Failed to save transaction: " + transaction.getTransactionReference(), e);
        }
        logger.info("Transaction Successfully saved: {}", transaction);
    }
	
	public List<Transaction> getTransactions(long accountNumber) throws DataAccessException {
		String sql = "SELECT transaction_id, account_number, transaction_type, amount, "
				+ "transaction_reference, transaction_date "
				+ "FROM transactions WHERE account_number = ? "
				+ "ORDER BY transaction_date DESC";
		
		List<Transaction> transactions = new ArrayList<>();
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setLong(1, accountNumber);
			
			try(ResultSet results = statement.executeQuery()) {
				while(results.next()) {
					transactions.add(mapRowToTransaction(results));
				}
			}
		}
		catch (SQLException e) {
			logger.error("Could not retrieve Transactions for account: {}", accountNumber, e);
			throw new DataAccessException("Could not retrieve Transactions for account: " + accountNumber, e);
		}
		return transactions;
	}
}
