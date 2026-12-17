package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.banking.database.CustomerDAO;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DuplicateEmailException;
import com.banking.model.Customer;

/** Customer creation and lookup (Scenario 1, rule 1). The DAO is a mock. */
@ExtendWith(MockitoExtension.class)
class CustomerOperationsTest {

	@Mock private CustomerDAO customerDAO;

	private CustomerOperations customerOperations;

	@BeforeEach
	void setUp() {
		customerOperations = new CustomerOperations(customerDAO);
	}

	@Test
	void createCustomer_returnsGeneratedCustomerId() throws Exception {
		when(customerDAO.createCustomer(any(Customer.class)))
				.thenReturn(new Customer(1_000_000, "Jane Doe", "jane@example.com", "5551234567"));

		assertEquals(1_000_000, customerOperations.createCustomer("Jane Doe", "jane@example.com", "5551234567"));
	}

	@Test
	void createCustomer_duplicateEmail_isRejected() throws Exception {
		when(customerDAO.createCustomer(any(Customer.class)))
				.thenThrow(new DuplicateEmailException("A customer with email jane@example.com already exists."));

		assertThrows(DuplicateEmailException.class,
				() -> customerOperations.createCustomer("Janet Doe", "jane@example.com", "5550000000"));
	}

	@Test
	void viewCustomer_existing_returnsDetails() throws Exception {
		when(customerDAO.viewCustomer(any(Customer.class)))
				.thenReturn(new Customer(1_000_000, "Jane Doe", "jane@example.com", "5551234567"));

		Customer customer = customerOperations.viewCustomer(1_000_000);
		assertEquals("Jane Doe", customer.getCustomerName());
		assertEquals("jane@example.com", customer.getEmail());
	}

	@Test
	void viewCustomer_unknown_throwsCustomerNotFound() throws Exception {
		when(customerDAO.viewCustomer(any(Customer.class)))
				.thenThrow(new CustomerNotFoundException("Could not load customer from database with ID: 1000099"));

		assertThrows(CustomerNotFoundException.class, () -> customerOperations.viewCustomer(1_000_099));
	}
}