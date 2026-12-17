package com.banking.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.DataAccessException;
import com.banking.exception.DuplicateEmailException;
import com.banking.model.Customer;

public class CustomerDAO {
	private static final Logger logger = LoggerFactory.getLogger(CustomerDAO.class);
	
	private Customer mapRowToCustomer(ResultSet result) throws SQLException{
		Customer customer = new Customer();
		customer.setCusomerID(result.getInt("customer_id"));
		customer.setCustomerName(result.getString("customer_name"));
		customer.setEmail(result.getString("email"));
		customer.setPhone(result.getString("phone"));
		logger.info("Customer successfully retrieved: {}", customer);
		return customer;
	}
	
	
	public Customer createCustomer(Customer customer) throws DataAccessException, DuplicateEmailException {
		String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, customer.getCustomerName());
			statement.setString(2, customer.getEmail());
			statement.setString(3, customer.getPhone());
			statement.executeUpdate();
			try (ResultSet rs = statement.getGeneratedKeys()) {
				if (rs.next()) {
					customer.setCusomerID(rs.getInt(1));
					logger.info("Customer successfully created with ID: {}", customer.getCustomerID());
					return customer;
				}
			}
		} catch (SQLIntegrityConstraintViolationException e) {
			logger.warn("Duplicate email: {}", customer.getEmail());
			throw new DuplicateEmailException("A customer with email " + customer.getEmail() + " already exists."); 
		}
		catch (SQLException e) {
			logger.error("Could not create customer: {}", customer.getCustomerName(), e);
			throw new DataAccessException("Could not create customer: " + customer.getCustomerName(), e);
		}
		logger.warn("No generated key returned when creating customer: {}", customer.getCustomerName());
	    throw new DataAccessException("Could not create customer: no customer ID was returned");	
	    }
	
	public Customer viewCustomer(Customer customer) throws CustomerNotFoundException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql)) {
			statement.setInt(1, customer.getCustomerID());
			try (ResultSet result = statement.executeQuery()) {
				if (result.next()) {
					return mapRowToCustomer(result);
				} else {
					logger.warn("Customer {} could not be retrieved from the database. ", customer.getCustomerID());
					throw new CustomerNotFoundException("Could not load customer from database with ID: " + customer.getCustomerID());
				}
			}
		} catch (SQLException e) {
			logger.error("Customer {} could not be retrieved from the database. ", customer.getCustomerID(), e);
			throw new CustomerNotFoundException("Could not fetch customer account");
		}
	}
}
