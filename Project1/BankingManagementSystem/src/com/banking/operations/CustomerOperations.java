package com.banking.operations;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.database.CustomerDAO;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.DuplicateEmailException;
import com.banking.model.Customer;

public class CustomerOperations {	
	private final CustomerDAO customerDAO;
	private static final Logger logger = LoggerFactory.getLogger(CustomerOperations.class);

	
	public CustomerOperations() {
		this(new CustomerDAO());
	}

	public CustomerOperations(CustomerDAO customerDAO) {
		this.customerDAO = customerDAO;
	}
	public int createCustomer(String name, String email, String phone) throws CustomerNotFoundException, DataAccessException, DuplicateEmailException {
		Customer customer = new Customer(name, email, phone);
		customer = customerDAO.createCustomer(customer);
		if (customer != null) {
			logger.info("Creating customer {} with email: {}", name, email);
			return customer.getCustomerID();
		}
		logger.warn("Customer creation returned null for email: {}", email);
		return -1;
	}
	
	public Customer viewCustomer(int customerID) throws CustomerNotFoundException {
		Customer customer = new Customer(customerID);
		logger.info("Customer {} with email {} retrieved", customer.getCustomerName(), customer.getEmail());
		return customerDAO.viewCustomer(customer);	
	}
}
