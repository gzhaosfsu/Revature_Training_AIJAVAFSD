package com.banking.exception;

/**
 * Base class for every expected banking error. Main catches this one type
 * and shows its message to the user.
 */
public class BankingException extends Exception {

	private static final long serialVersionUID = 1L;

	public BankingException(String message) {
		super(message);
	}

	public BankingException(String message, Throwable cause) {
		super(message, cause);
	}
}
