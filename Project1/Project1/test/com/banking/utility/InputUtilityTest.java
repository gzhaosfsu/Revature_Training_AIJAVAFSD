package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Console input validation (rule 11): bad input is rejected and the user is asked again.
 * Each test types its lines through a Scanner built from a String.
 */
class InputUtilityTest {

	private final PrintStream originalOut = System.out;
	private final ByteArrayOutputStream output = new ByteArrayOutputStream();

	@BeforeEach
	void captureConsole() {
		System.setOut(new PrintStream(output));
	}

	@AfterEach
	void restoreConsole() {
		System.setOut(originalOut);
	}

	/** An InputUtility that reads the given lines as if the user typed them. */
	private static InputUtility typed(String... lines) {
		return new InputUtility(new Scanner(String.join("\n", lines) + "\n"));
	}

	private String console() {
		return output.toString();
	}

	// ---------- Amounts (rules 4 and 5) ----------

	@Test
	void getAmount_rejectsTextZeroAndNegative_thenAcceptsValid() {
		BigDecimal amount = typed("abc", "0", "-5", "12.50").getAmount();

		assertEquals(new BigDecimal("12.50"), amount);
		assertTrue(console().contains("Please enter a numeric amount"));
		assertTrue(console().contains("must be positive"));
	}

	@Test
	void getAmount_moreThanTwoDecimals_isRejected() {
		// Fails until getAmount checks amount.scale() > 2 (the database column is DECIMAL(12,2))
		assertEquals(new BigDecimal("1.23"), typed("1.234", "1.23").getAmount());
	}

	// ---------- Account number and customer ID ----------

	@Test
	void getAccountNumber_rejectsTextAndTooSmall_thenAccepts() {
		assertEquals(1_000_005L, typed("x", "99", "1000005").getAccountNumber());
		assertTrue(console().contains("Please enter a numeric Account Number"));
	}

	@Test
	void getAccountNumber_customPrompt_isShown() {
		typed("1000000").getAccountNumber("Please enter the account number to transfer from: ");
		assertTrue(console().contains("transfer from"));
	}

	@Test
	void getCustomerID_rejectsTextAndIdsBelowFirstCustomer() {
		assertEquals(1_000_000, typed("abc", "5", "1000000").getCustomerID());
	}

	// ---------- Customer details (Scenario 1) ----------

	@Test
	void getCustomerName_rejectsEmptyAndDigits_andCollapsesSpaces() {
		assertEquals("Jane Doe", typed("", "Jo3", "  Jane   Doe ").getCustomerName());
		assertTrue(console().contains("Name cannot be empty"));
	}

	@Test
	void getCustomerEmail_rejectsInvalidFormat() {
		assertEquals("jane@example.com", typed("", "jane", "jane@", "jane@example.com").getCustomerEmail());
	}

	@Test
	void getCustomerNumber_requiresExactlyTenDigits() {
		assertEquals("5551234567", typed("12345", "555-123-4567", "55512345678", "5551234567").getCustomerNumber());
	}

	// ---------- Account type (Scenario 2) ----------

	@Test
	void getAccountType_isCaseInsensitive_andRejectsOthers() {
		assertEquals("Savings", typed("checking", "SAVINGS").getAccountType());
		assertEquals("Current", typed("current").getAccountType());
	}

	// ---------- Transaction filter choice (option 8) ----------

	@Test
	void getTransactionType_mapsChoicesToTypes() {
		assertEquals("ALL", typed("").getTransactionType());
		assertEquals("ALL", typed("a").getTransactionType());
		assertEquals("DEPOSIT", typed("d").getTransactionType());
		assertEquals("WITHDRAWAL", typed("W").getTransactionType());
		assertEquals("TRANSFER", typed("x", "t").getTransactionType());
		assertTrue(console().contains("Please enter A, D, W or T"));
	}
}