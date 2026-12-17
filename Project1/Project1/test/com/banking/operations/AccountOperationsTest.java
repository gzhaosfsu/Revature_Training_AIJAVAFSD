package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.banking.database.AccountDAO;
import com.banking.database.DBConnection;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidAmountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;

/**
 * Deposit, withdraw, transfer and account creation, including the failure scenarios.
 * No database: DBConnection.getConnection() returns a mock Connection, and the DAOs are mocks,
 * so the tests can check that every operation commits on success and rolls back on failure.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccountOperationsTest {

	private static final long SAVINGS_NO = 1_000_000L;
	private static final long CURRENT_NO = 1_000_001L;
	private static final long MISSING_NO = 9_999_999L;

	@Mock private CustomerOperations customerOperations;
	@Mock private TransactionOperations transactionOperations;
	@Mock private AccountDAO accountDAO;
	@Mock private Connection conn;

	private MockedStatic<DBConnection> dbConnection;
	private AccountOperations accountOperations;
	private SavingsAccount savings;
	private CurrentAccount current;

	@BeforeEach
	void setUp() throws Exception {
		// Every DBConnection.getConnection() call inside AccountOperations returns the mock connection
		dbConnection = mockStatic(DBConnection.class);
		dbConnection.when(DBConnection::getConnection).thenReturn(conn);

		accountOperations = new AccountOperations(customerOperations, transactionOperations, accountDAO);
		savings = new SavingsAccount(SAVINGS_NO, 1_000_000, new BigDecimal("500.00"), LocalDate.now());
		current = new CurrentAccount(CURRENT_NO, 1_000_001, new BigDecimal("50.00"), LocalDate.now());

		when(accountDAO.getAccount(SAVINGS_NO, conn)).thenReturn(savings);
		when(accountDAO.getAccount(CURRENT_NO, conn)).thenReturn(current);
		when(accountDAO.getAccount(MISSING_NO, conn)).thenThrow(new InvalidAccountException("Account not found: " + MISSING_NO));
	}

	@AfterEach
	void tearDown() {
		dbConnection.close();
	}

	// ---------- Deposit (Scenario 3) ----------

	@Test
	@DisplayName("Deposit: balance updated, history recorded, then committed (in that order)")
	void deposit_valid_updatesRecordsAndCommits() throws Exception {
		accountOperations.depositAccount(CURRENT_NO, new BigDecimal("25.00"));

		assertEquals(0, new BigDecimal("75.00").compareTo(current.getBalance()));
		InOrder order = inOrder(conn, accountDAO, transactionOperations);
		order.verify(conn).setAutoCommit(false);
		order.verify(accountDAO).updateAccount(current, conn);
		order.verify(transactionOperations).depositTransaction(current, new BigDecimal("25.00"), conn);
		order.verify(conn).commit();
		verify(conn, never()).rollback();
	}

	@Test
	void deposit_unknownAccount_throwsAndRollsBack() throws Exception {
		assertThrows(InvalidAccountException.class,
				() -> accountOperations.depositAccount(MISSING_NO, new BigDecimal("25.00")));
		verify(conn).rollback();
		verify(conn, never()).commit();
	}

	@Test
	void deposit_zeroAmount_throwsAndChangesNothing() throws Exception {
		assertThrows(InvalidAmountException.class, () -> accountOperations.depositAccount(CURRENT_NO, BigDecimal.ZERO));
		verify(accountDAO, never()).updateAccount(any(), any());
		verify(conn, never()).commit();
	}

	@Test
	@DisplayName("Deposit: if the history row cannot be saved, the balance update is rolled back (rule 10)")
	void deposit_historyInsertFails_rollsBack() throws Exception {
		doThrow(new DataAccessException("disk full"))
				.when(transactionOperations).depositTransaction(any(), any(), eq(conn));

		assertThrows(DataAccessException.class,
				() -> accountOperations.depositAccount(CURRENT_NO, new BigDecimal("25.00")));
		verify(conn).rollback();
		verify(conn, never()).commit();
	}

	// ---------- Withdraw (Scenario 4) ----------

	@Test
	void withdraw_valid_updatesRecordsAndCommits() throws Exception {
		accountOperations.withdrawAccount(SAVINGS_NO, new BigDecimal("100.00"));

		assertEquals(0, new BigDecimal("400.00").compareTo(savings.getBalance()));
		verify(accountDAO).updateAccount(savings, conn);
		verify(transactionOperations).withdrawTransaction(savings, new BigDecimal("100.00"), conn);
		verify(conn).commit();
	}

	@Test
	@DisplayName("Withdraw: Savings cannot go below 100.00; nothing is saved")
	void withdraw_belowSavingsMinimum_rollsBackAndRecordsNothing() throws Exception {
		assertThrows(InsufficientBalanceException.class,
				() -> accountOperations.withdrawAccount(SAVINGS_NO, new BigDecimal("400.01")));
		verify(accountDAO, never()).updateAccount(any(), any());
		verify(transactionOperations, never()).withdrawTransaction(any(), any(), any());
		verify(conn).rollback();
		verify(conn, never()).commit();
	}

	@Test
	void withdraw_moreThanCurrentBalance_throwsInsufficientBalance() throws Exception {
		assertThrows(InsufficientBalanceException.class,
				() -> accountOperations.withdrawAccount(CURRENT_NO, new BigDecimal("50.01")));
		verify(conn, never()).commit();
	}

	// ---------- Transfer (Scenario 5, rules 7, 8 and 9) ----------

	@Test
	@DisplayName("Transfer: debit, credit and both history rows in ONE transaction, then commit")
	void transfer_valid_movesMoneyRecordsAndCommits() throws Exception {
		accountOperations.transferAccount(CURRENT_NO, SAVINGS_NO, new BigDecimal("30.00"));

		verify(conn).setAutoCommit(false);
		verify(accountDAO).transferAccount(current, savings, new BigDecimal("30.00"), conn);
		verify(transactionOperations).transferTransaction(current, savings, new BigDecimal("30.00"), conn);
		verify(conn).commit();
		verify(conn, never()).rollback();
	}

	@Test
	@DisplayName("Transfer: same sender and receiver is rejected before touching the database (rule 7)")
	void transfer_sameAccount_rejectedWithoutDatabase() {
		assertThrows(InvalidAccountException.class,
				() -> accountOperations.transferAccount(SAVINGS_NO, SAVINGS_NO, BigDecimal.TEN));
		dbConnection.verify(DBConnection::getConnection, never());
	}

	@Test
	void transfer_zeroOrNegativeAmount_rejectedWithoutDatabase() {
		assertThrows(InvalidAmountException.class,
				() -> accountOperations.transferAccount(CURRENT_NO, SAVINGS_NO, BigDecimal.ZERO));
		assertThrows(InvalidAmountException.class,
				() -> accountOperations.transferAccount(CURRENT_NO, SAVINGS_NO, new BigDecimal("-5")));
		dbConnection.verify(DBConnection::getConnection, never());
	}

	@Test
	@DisplayName("Transfer: destination must exist (rule 8); no money moves")
	void transfer_destinationMissing_noMoneyMoves() throws Exception {
		assertThrows(InvalidAccountException.class,
				() -> accountOperations.transferAccount(SAVINGS_NO, MISSING_NO, BigDecimal.TEN));
		verify(accountDAO, never()).transferAccount(any(), any(), any(), any());
		verify(conn, never()).commit();
	}

	@Test
	@DisplayName("Transfer: the Savings minimum applies to transfers too; no money moves")
	void transfer_fromSavingsBelowMinimum_noMoneyMoves() throws Exception {
		assertThrows(InsufficientBalanceException.class,
				() -> accountOperations.transferAccount(SAVINGS_NO, CURRENT_NO, new BigDecimal("450.00")));
		verify(accountDAO, never()).transferAccount(any(), any(), any(), any());
		verify(conn, never()).commit();
	}

	@Test
	@DisplayName("Transfer: if recording the history fails, the whole transfer is rolled back (rule 9)")
	void transfer_historyInsertFails_rollsBack() throws Exception {
		doThrow(new DataAccessException("disk full"))
				.when(transactionOperations).transferTransaction(any(), any(), any(), eq(conn));

		assertThrows(DataAccessException.class,
				() -> accountOperations.transferAccount(CURRENT_NO, SAVINGS_NO, new BigDecimal("30.00")));
		verify(conn).rollback();
		verify(conn, never()).commit();
	}

	// ---------- Create account (Scenario 2, rule 3) ----------

	@Test
	void createAccount_existingCustomer_returnsNewAccountNumber() throws Exception {
		Customer customer = new Customer(1_000_000, "Jane Doe", "jane@example.com", "5551234567");
		when(customerOperations.viewCustomer(1_000_000)).thenReturn(customer);
		when(accountDAO.createAccount(customer, "Savings")).thenReturn(1_000_005L);

		assertEquals(1_000_005L, accountOperations.createAccount(1_000_000, "Savings"));
	}

	@Test
	@DisplayName("Create account: only for an existing customer (rule 3)")
	void createAccount_unknownCustomer_throwsAndCreatesNothing() throws Exception {
		when(customerOperations.viewCustomer(1_000_099))
				.thenThrow(new CustomerNotFoundException("Could not load customer from database with ID: 1000099"));

		assertThrows(CustomerNotFoundException.class, () -> accountOperations.createAccount(1_000_099, "Savings"));
		verify(accountDAO, never()).createAccount(any(), any());
	}

	// ---------- Balance enquiry / account details ----------

	@Test
	void checkAccount_returnsAccountDetails() throws Exception {
		when(accountDAO.getAccount(CURRENT_NO)).thenReturn(current);
		Account account = accountOperations.checkAccount(CURRENT_NO);
		assertEquals(0, new BigDecimal("50.00").compareTo(account.getBalance()));
		assertEquals("Current", account.getAccountType());
	}
}