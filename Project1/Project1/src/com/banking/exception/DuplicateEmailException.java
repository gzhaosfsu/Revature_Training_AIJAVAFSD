package com.banking.exception;

/** Thrown when a customer is created with an email that is already registered. */
public class DuplicateEmailException extends BankingException {

	private static final long serialVersionUID = 1L;

	public DuplicateEmailException(String message) {
		super(message);
	}
}