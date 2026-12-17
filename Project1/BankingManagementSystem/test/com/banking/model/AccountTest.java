package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAmountException;

/** Business rules inside the model classes (rules 4, 5 and 6, plus the Savings minimum balance). */
class AccountTest {

	private static SavingsAccount savings(String balance) {
		return new SavingsAccount(1_000_000L, 1_000_000, new BigDecimal(balance), LocalDate.now());
	}

	private static CurrentAccount current(String balance) {
		return new CurrentAccount(1_000_001L, 1_000_000, new BigDecimal(balance), LocalDate.now());
	}

	// ---------- Deposit (rule 4) ----------

	@Test
	@DisplayName("Deposit of a positive amount increases the balance")
	void deposit_positiveAmount_increasesBalance() throws Exception {
		CurrentAccount account = current("50.00");
		account.deposit(new BigDecimal("25.50"));
		assertEquals(0, new BigDecimal("75.50").compareTo(account.getBalance()));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "0.00", "-1", "-0.01" })
	@DisplayName("Deposit of zero or a negative amount is rejected")
	void deposit_zeroOrNegative_throwsInvalidAmount(String amount) {
		CurrentAccount account = current("50.00");
		assertThrows(InvalidAmountException.class, () -> account.deposit(new BigDecimal(amount)));
		assertEquals(0, new BigDecimal("50.00").compareTo(account.getBalance()));
	}

	@Test
	void deposit_null_throwsInvalidAmount() {
		assertThrows(InvalidAmountException.class, () -> current("50.00").deposit(null));
	}

	// ---------- Current account withdrawal (rules 5 and 6) ----------

	@Test
	void currentWithdraw_wholeBalance_leavesZero() throws Exception {
		CurrentAccount account = current("50.00");
		assertTrue(account.withdraw(new BigDecimal("50.00")));
		assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
	}

	@Test
	@DisplayName("Withdrawal cannot exceed the available balance (rule 6)")
	void currentWithdraw_moreThanBalance_throwsAndKeepsBalance() {
		CurrentAccount account = current("50.00");
		assertThrows(InsufficientBalanceException.class, () -> account.withdraw(new BigDecimal("50.01")));
		assertEquals(0, new BigDecimal("50.00").compareTo(account.getBalance()));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "-5" })
	@DisplayName("Withdrawal of zero or a negative amount is an invalid amount (rule 5)")
	void currentWithdraw_zeroOrNegative_throwsInvalidAmount(String amount) {
		// Fails until Account.withdraw checks the amount before the balance (it currently throws InsufficientBalanceException)
		assertThrows(InvalidAmountException.class, () -> current("50.00").withdraw(new BigDecimal(amount)));
	}

	// ---------- Savings account withdrawal (overridden rule: keep 100.00) ----------

	@Test
	@DisplayName("Savings: withdrawing down to exactly the 100.00 minimum is allowed")
	void savingsWithdraw_toExactlyMinimum_isAllowed() throws Exception {
		SavingsAccount account = savings("500.00");
		account.withdraw(new BigDecimal("400.00"));
		assertEquals(0, new BigDecimal("100.00").compareTo(account.getBalance()));
	}

	@Test
	@DisplayName("Savings: going below the 100.00 minimum is rejected and the balance is unchanged")
	void savingsWithdraw_belowMinimum_throwsAndKeepsBalance() {
		SavingsAccount account = savings("500.00");
		assertThrows(InsufficientBalanceException.class, () -> account.withdraw(new BigDecimal("400.01")));
		assertEquals(0, new BigDecimal("500.00").compareTo(account.getBalance()));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "-5" })
	void savingsWithdraw_zeroOrNegative_throwsInvalidAmount(String amount) {
		assertThrows(InvalidAmountException.class, () -> savings("500.00").withdraw(new BigDecimal(amount)));
	}

	// ---------- Inheritance ----------

	@Test
	void accountType_isSetBySubclass() {
		assertEquals("Savings", savings("0").getAccountType());
		assertEquals("Current", current("0").getAccountType());
	}
}