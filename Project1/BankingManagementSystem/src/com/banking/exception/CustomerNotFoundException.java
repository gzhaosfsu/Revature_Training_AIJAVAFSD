package com.banking.exception;

public class CustomerNotFoundException extends BankingException{

	private static final long serialVersionUID = 1L;

	public CustomerNotFoundException(String message) {
		super(message);
	}
}
