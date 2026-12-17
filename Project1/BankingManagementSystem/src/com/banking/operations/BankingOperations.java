package com.banking.operations;

import com.banking.BankOperations;
import com.banking.database.AccountDAO;
import com.banking.database.CustomerDAO;
import com.banking.database.TransactionDAO;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.DuplicateEmailException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;


public class BankingOperations implements BankOperations {
	private final CustomerOperations customerOperations;
    private final TransactionOperations transactionOperations;
    private final AccountOperations accountOperations;

    public BankingOperations() {
        AccountDAO accountDAO = new AccountDAO();
        CustomerDAO customerDAO = new CustomerDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        this.customerOperations = new CustomerOperations(customerDAO);
        this.transactionOperations = new TransactionOperations(accountDAO, transactionDAO);
        this.accountOperations = new AccountOperations(customerOperations, transactionOperations, accountDAO);

    }

    // Constructor injection for JUnit testing
    public BankingOperations(AccountOperations accountOperations,
                             CustomerOperations customerOperations,
                             TransactionOperations transactionOperations) {
        this.accountOperations = accountOperations;
        this.customerOperations = customerOperations;
        this.transactionOperations = transactionOperations;
    }

	@Override
	public int createCustomer(String name, String email, String phone) throws CustomerNotFoundException, DataAccessException, DuplicateEmailException {
		return customerOperations.createCustomer(name, email, phone);
	}

	@Override
	public long createAccount(int customerID, String accountType) throws DataAccessException, CustomerNotFoundException {
		return accountOperations.createAccount(customerID, accountType);
	}

	@Override
	public Customer viewCustomer(int customerID) throws CustomerNotFoundException {
		return customerOperations.viewCustomer(customerID);
	}

	@Override
	public void depositAccount(long accountID, BigDecimal amount) throws InvalidAccountException, DataAccessException, InvalidAmountException {
		accountOperations.depositAccount(accountID, amount);
	}

	@Override
	public void withdrawAccount(long accountID, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException, DataAccessException, InvalidAmountException {
		accountOperations.withdrawAccount(accountID, amount);
	}

	@Override
	public Account checkAccount(long accountID) throws InvalidAccountException, DataAccessException {
		return accountOperations.checkAccount(accountID);
	}

	@Override
	public void transferAccount(long fromAccount, long toAccount, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException, InvalidAmountException, DataAccessException, SQLException {
		accountOperations.transferAccount(fromAccount, toAccount, amount);
	}
	
	@Override
	public Map<String, BigDecimal> getTransactionSummary(List<Transaction> transactions) {
		return transactionOperations.getTransactionSummary(transactions);
	}

	@Override
	public Map<String, Long> getTransactionCounts(List<Transaction> transactions) {
		return transactionOperations.getTransactionCounts(transactions);
	}
	
	@Override
	public List<Transaction> viewTransaction(long accountID, String transactionType) throws InvalidAccountException, DataAccessException {
		return transactionOperations.viewTransactions(accountID, transactionType);
	}

	}

