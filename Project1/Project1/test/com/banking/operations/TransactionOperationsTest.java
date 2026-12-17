package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.banking.database.AccountDAO;
import com.banking.database.TransactionDAO;
import com.banking.exception.InvalidAccountException;
import com.banking.model.CurrentAccount;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;

/** Recording transactions, the lambda filter and the Stream summaries. No database: the DAOs are mocks. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TransactionOperationsTest {

	private static final long ACCOUNT = 1_000_000L;

	@Mock private AccountDAO accountDAO;
	@Mock private TransactionDAO transactionDAO;
	@Mock private Connection conn;

	private TransactionOperations transactionOperations;
	private List<Transaction> history;

	private static Transaction tx(String type, String amount, String reference) {
		return new Transaction(ACCOUNT, type, new BigDecimal(amount), reference, LocalDateTime.now());
	}

	@BeforeEach
	void setUp() {
		transactionOperations = new TransactionOperations(accountDAO, transactionDAO);
		history = List.of(
				tx("DEPOSIT", "100.00", "DEP-1"),
				tx("WITHDRAWAL", "20.00", "WIT-1"),
				tx("TRANSFER", "-30.00", "TRA-1"),   // sent
				tx("TRANSFER", "5.00", "TRA-2"),     // received
				tx("DEPOSIT", "10.00", "DEP-2"));
	}

	// ---------- Lambda filter ----------

	@Test
	void filterTransactions_withLambda_keepsOnlyMatchingRecords() {
		List<Transaction> deposits = transactionOperations.filterTransactions(history,
				t -> "DEPOSIT".equals(t.getTransactionType()));
		assertEquals(2, deposits.size());
		assertTrue(deposits.stream().allMatch(t -> "DEPOSIT".equals(t.getTransactionType())));
	}

	@Test
	void viewTransactions_all_returnsWholeHistory() throws Exception {
		when(transactionDAO.getTransactions(ACCOUNT)).thenReturn(history);
		assertEquals(5, transactionOperations.viewTransactions(ACCOUNT, "ALL").size());
	}

	@Test
	void viewTransactions_byType_returnsOnlyThatType() throws Exception {
		when(transactionDAO.getTransactions(ACCOUNT)).thenReturn(history);

		assertEquals(2, transactionOperations.viewTransactions(ACCOUNT, "DEPOSIT").size());
		assertEquals(1, transactionOperations.viewTransactions(ACCOUNT, "WITHDRAWAL").size());
		assertEquals(2, transactionOperations.viewTransactions(ACCOUNT, "TRANSFER").size());
	}

	@Test
	void viewTransactions_accountNumberZero_isRejectedWithoutDatabase() {
		assertThrows(InvalidAccountException.class, () -> transactionOperations.viewTransactions(0L));
		verifyNoInteractions(accountDAO, transactionDAO);
	}

	@Test
	void viewTransactions_unknownAccount_throwsInvalidAccount() throws Exception {
		when(accountDAO.getAccount(9_999_999L)).thenThrow(new InvalidAccountException("Account not found: 9999999"));
		assertThrows(InvalidAccountException.class, () -> transactionOperations.viewTransactions(9_999_999L, "ALL"));
	}

	// ---------- Stream summaries ----------

	@Test
	void getTransactionSummary_totalsPerType_transferIsNet() {
		Map<String, BigDecimal> summary = transactionOperations.getTransactionSummary(history);

		assertEquals(3, summary.size());
		assertEquals(0, new BigDecimal("110.00").compareTo(summary.get("DEPOSIT")));
		assertEquals(0, new BigDecimal("20.00").compareTo(summary.get("WITHDRAWAL")));
		assertEquals(0, new BigDecimal("-25.00").compareTo(summary.get("TRANSFER")));   // -30 sent + 5 received
	}

	@Test
	void getTransactionSummary_emptyHistory_isEmpty() {
		assertTrue(transactionOperations.getTransactionSummary(List.of()).isEmpty());
	}

	@Test
	void getTransactionCounts_countsPerType() {
		Map<String, Long> counts = transactionOperations.getTransactionCounts(history);

		assertEquals(2L, (long) counts.get("DEPOSIT"));
		assertEquals(1L, (long) counts.get("WITHDRAWAL"));
		assertEquals(2L, (long) counts.get("TRANSFER"));
	}

	@Test
	void getTransactionSummary_forAccount_readsHistoryFromDatabase() throws Exception {
		when(transactionDAO.getTransactions(ACCOUNT)).thenReturn(history);
		assertEquals(0, new BigDecimal("110.00").compareTo(transactionOperations.getTransactionSummary(ACCOUNT).get("DEPOSIT")));
	}

	// ---------- Recording (rule 10 and the transfer design note) ----------

	@Test
	void depositTransaction_recordsOneDepositRow() throws Exception {
		CurrentAccount account = new CurrentAccount(ACCOUNT, 1_000_000, new BigDecimal("75.00"), LocalDate.now());
		transactionOperations.depositTransaction(account, new BigDecimal("25.00"), conn);

		ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
		verify(transactionDAO).insertTransaction(eq(conn), saved.capture());
		assertEquals("DEPOSIT", saved.getValue().getTransactionType());
		assertEquals(ACCOUNT, saved.getValue().getAccountNumber());
		assertEquals(0, new BigDecimal("25.00").compareTo(saved.getValue().getAmount()));
	}

	@Test
	void withdrawTransaction_recordsOneWithdrawalRow() throws Exception {
		CurrentAccount account = new CurrentAccount(ACCOUNT, 1_000_000, new BigDecimal("30.00"), LocalDate.now());
		transactionOperations.withdrawTransaction(account, new BigDecimal("20.00"), conn);

		ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
		verify(transactionDAO).insertTransaction(eq(conn), saved.capture());
		assertEquals("WITHDRAWAL", saved.getValue().getTransactionType());
	}

	@Test
	void transferTransaction_recordsDebitAndCreditWithTheSameReference() throws Exception {
		SavingsAccount from = new SavingsAccount(1_000_000L, 1_000_000, new BigDecimal("470.00"), LocalDate.now());
		CurrentAccount to = new CurrentAccount(1_000_001L, 1_000_001, new BigDecimal("80.00"), LocalDate.now());

		transactionOperations.transferTransaction(from, to, new BigDecimal("30.00"), conn);

		ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
		verify(transactionDAO, times(2)).insertTransaction(eq(conn), saved.capture());
		Transaction debit = saved.getAllValues().get(0);
		Transaction credit = saved.getAllValues().get(1);

		assertEquals(1_000_000L, debit.getAccountNumber());
		assertEquals(0, new BigDecimal("-30.00").compareTo(debit.getAmount()));
		assertEquals(1_000_001L, credit.getAccountNumber());
		assertEquals(0, new BigDecimal("30.00").compareTo(credit.getAmount()));
		assertEquals("TRANSFER", debit.getTransactionType());
		assertEquals("TRANSFER", credit.getTransactionType());
		assertEquals(debit.getTransactionReference(), credit.getTransactionReference());
	}

	@Test
	void transferTransaction_twoIdenticalTransfers_getDifferentReferences() throws Exception {
		// Fails until the reference includes something unique (e.g. a millisecond timestamp)
		SavingsAccount from = new SavingsAccount(1_000_000L, 1_000_000, new BigDecimal("500.00"), LocalDate.now());
		CurrentAccount to = new CurrentAccount(1_000_001L, 1_000_001, new BigDecimal("0.00"), LocalDate.now());

		transactionOperations.transferTransaction(from, to, new BigDecimal("30.00"), conn);
		Thread.sleep(5);
		transactionOperations.transferTransaction(from, to, new BigDecimal("30.00"), conn);

		ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
		verify(transactionDAO, times(4)).insertTransaction(eq(conn), saved.capture());
		assertNotEquals(saved.getAllValues().get(0).getTransactionReference(),
				saved.getAllValues().get(2).getTransactionReference());
	}
}
