package com.banking;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import com.banking.utility.*;

public class Main {
	private static final Logger logger = LoggerFactory.getLogger(Main.class);
	
	public static void main(String[] args) {
		logger.info("Banking Management System started.");
		Scanner sc = new Scanner(System.in);
		boolean running = true;
		BankingMenu bankMenu = new BankingMenu(sc);
		
		while (running) {
			bankMenu.printMenu();
			if (!sc.hasNextLine()) {
				logger.info("User exited the Banking Management System.");
		        System.out.println("Thank you for banking with us");
		        running = false;
		        break;
			}
			String command = sc.nextLine().trim();
			try {
				switch (command) {
					case "1": { bankMenu.createCustomer();
						break;
					}
					
					case "2": {
						bankMenu.createAccount();
				        break;
					}
					
					case "3": {
						bankMenu.viewCustomer();
				        break;
					}
					
					case "4": {
						bankMenu.deposit();
				        break;
		
					}
					
					case "5": {
						bankMenu.withdraw();
				        break;
					}
					
					case "6": {
						bankMenu.checkAccount();
				        break;
					}
					
					case "7": {
						bankMenu.transfer();
				        break;
					}
					
					case "8": {
						bankMenu.viewTransactions();
				        break;
					}
				    
					case "9": {
						logger.info("User exited the Banking Management System.");
				        System.out.println("Thank you for banking with us");
				        running = false;
				        break;
					}
				    default:
				    	logger.debug("User entered invalid menu option: {}", command);
				        System.out.println("Invalid option");
				}
			}
			catch (NumberFormatException e) {
				logger.warn("Invalid number format entered on command '{}'", command, e);
                System.out.println("Invalid number format. Please enter numeric values where required.");
            } 
			catch (Exception e) {
				logger.error("Unhandled error executing menu command '{}'", command, e);
                System.out.println("Error: " + e.getMessage());
            }
		}
		sc.close();
        logger.info("Banking Management System shut down.");
	}
}
