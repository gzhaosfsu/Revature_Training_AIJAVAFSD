package com.banking.exception;

/** Wraps a database (JDBC) failure. Always keep the original SQLException as the cause. */
public class DataAccessException extends BankingException {

	private static final long serialVersionUID = 1L;

	public DataAccessException(String message) {
		super(message);
	}

	public DataAccessException(String message, Throwable cause) {
		super(message, cause);
	}
}