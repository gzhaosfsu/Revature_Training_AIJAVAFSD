package com.banking.utility;

public class AccountNumberGenerator {
	private static long accountNumbers = 1000000000;
	
	public long generateAccountNumber() {
		return accountNumbers++;
	}
}
