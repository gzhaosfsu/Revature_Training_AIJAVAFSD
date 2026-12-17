package com.banking.utility;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

public class InputUtility {
	private Scanner sc;
	
	public InputUtility(Scanner sc) {
		this.sc = sc;
	}
	
	int getCustomerID() throws NumberFormatException {
		while(true) {
			System.out.println("Please enter your Customer ID");
			String input = sc.nextLine().trim();	
			try {
				// type casts to Integer to ensure input type
				int id = Integer.parseInt(input);
				if (id >= 1000000) {
					return id;
				}
				System.out.println("Error: Invalid Input. CustomerID must be positive");
			} 
			catch (NumberFormatException e){
				System.out.println("Error: Invalid Input. Please enter a numeric CustomerID");
			}
		}
	}

	public String getCustomerName() {
		while (true) {
			System.out.println("Please enter your full name: ");
			String input = sc.nextLine().trim();
			if (input.isEmpty() || input.isBlank()) {
				System.out.println("Error: Name cannot be empty");
			}
			// checks if the sting contains non ASCII characters and whitespace
			else if (!input.matches("^[a-zA-Z\\s]+$")) {
				System.out.println("Error: Name can only include Characters");
			}
			else {
				// removes trailing whitespace within the string 
				return input.replaceAll("\\s+", " ");
			}
		}
	}

	public String getAccountType() {
		while (true) {
			System.out.println("What kind of account would you like to create? (\"Savings\" or \"Current\") ");
			String input = sc.nextLine().trim();
			if (input.equalsIgnoreCase("Savings")) {
				return "Savings";
			}
			if (input.equalsIgnoreCase("Current")) {
				return "Current";
			}
			else {
				System.out.println("Error: Invalid Account Type. Please enter either \"Savings\" or \"Current\"");
			}
		}
	}

	public String getCustomerEmail() {
		while (true) {
			System.out.println("Please enter your email: ");
			String input = sc.nextLine().trim();
			if (input.isEmpty() || input.isBlank()) {
				System.out.println("Error: Email cannot be empty");
			}
			else if (!input.matches("^[A-Za-z0-9]+@[A-Za-z]+\\.[A-Za-z]{2,}$")) {
				System.out.println("Error: Invalid Email Format. Required alphanumeric emails");
			}
			else {
				return input;
			}
		}
	}

	public String getCustomerNumber() {
		while (true) {
			System.out.println("Please enter your phone number: ");
			String input = sc.nextLine().trim();
			// ensures that only numeric values are accepted and only allows 10 digits
			if (input.matches("[0-9]{10}")) {
				return input;
			}
			else {
				System.out.println("Error: Invalid phone number. Please enter a 10 digit numeric phone number value");
			}
		}
	}

	public long getAccountNumber() {
		return getAccountNumber("Please enter the account number: ");
	}
	
	public long getAccountNumber(String message) {
		while (true) {
			System.out.println(message);
			String input = sc.nextLine().trim();
			try {
				// type casts to long to ensure input type
				long accountNumber = Long.parseLong(input);
				if (accountNumber >= 100000) {
					return accountNumber;
				}
				System.out.println("Error: Invalid Input. Account Number starts at 10000000");
			}
			catch (NumberFormatException e){
				System.out.println("Error: Invalid Input. Please enter a numeric Account Number");
			}
		}		
	}

	public BigDecimal getAmount() {
		while (true) {
			return getAmount("Please enter the amount for your transaction: ");
		}
	}
	
	public BigDecimal getAmount(String message) {
		while (true) {
			System.out.println(message);
			String input = sc.nextLine().trim();
			try {
				// type casts to ensure input type
				BigDecimal amount = new BigDecimal(input);
				if (amount.compareTo(BigDecimal.ZERO) > 0) {
					return amount.setScale(2, RoundingMode.HALF_UP);
				}
				else if (amount.scale() > 2) {
					return amount.setScale(2, RoundingMode.HALF_UP);
				}
				System.out.println("Error: Invalid amount. Transaction amount must be positive");
			}
			catch (NumberFormatException e){
				System.out.println("Error: Invalid Input. Please enter a numeric amount");
			}
		}
	}
	
	public String getTransactionType() {
		while (true) {
			System.out.println("Show [A]ll, [D]eposits, [W]ithdrawals or [T]ransfers? (press Enter for all)");
			String input = sc.nextLine().trim().toUpperCase();
			switch (input) {
				case "", "A":
					return "ALL";
				case "D":
					return "DEPOSIT";
				case "W":
					return "WITHDRAWAL";
				case "T":
					return "TRANSFER";
				default:
					System.out.println("Error: Please enter A, D, W or T");
			}
		}
	}
}
 