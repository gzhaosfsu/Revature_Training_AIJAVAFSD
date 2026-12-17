package com.banking;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.sql.SQLException;

import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.DuplicateEmailException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.*;

public interface BankOperations {
	int createCustomer(String name, String email, String phone) 
			throws CustomerNotFoundException, DataAccessException, DuplicateEmailException;
	
	long createAccount(int customerID, String accountType) 
			throws DataAccessException, CustomerNotFoundException;
	
	Customer viewCustomer(int customerID) throws CustomerNotFoundException;
	
	Account checkAccount(long accountID) 
			throws InvalidAccountException, DataAccessException;
	
	void depositAccount(long accountID, BigDecimal amount) 
			throws InvalidAccountException, DataAccessException, InvalidAmountException;
	
	void withdrawAccount(long accountID, BigDecimal amount) 
			throws InvalidAccountException, InsufficientBalanceException, DataAccessException, InvalidAmountException;

	
	public void transferAccount(long fromAccount, long toAccount, BigDecimal amount) 
			throws InvalidAccountException, InsufficientBalanceException, InvalidAmountException, DataAccessException, SQLException;
	
	List<Transaction> viewTransaction(long accountID, String transactionType) 
			throws InvalidAccountException, DataAccessException;

	Map<String, BigDecimal> getTransactionSummary(List<Transaction> transactions);

	Map<String, Long> getTransactionCounts(List<Transaction> transactions);
}
