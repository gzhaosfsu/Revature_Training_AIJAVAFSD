package com.banking.model;

public class Customer {
	private int customerID;
	private String customerName;
	private String email;
	private String phone;
	
	public Customer(int customerID, String customerName, String email, String phone) {
		this.customerID = customerID;
		this.customerName = customerName;
		this.email = email;
		this.phone = phone;
	}
	
	public Customer() {
		
	};

	public Customer(int customerID) {
		this.customerID = customerID;
	}

	public Customer(String name, String email, String phone) {
		this.customerName = name;
		this.email = email;
		this.phone = phone;
	}

	public int getCustomerID() {
		return customerID;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	@Override
	public String toString() {
		return "Customer: \ncustomerID: " + customerID + ", customerName: " + customerName + ", email: " + email + ", phone: "
				+ phone;
	}

	public void setCusomerID(int customerID) {
		this.customerID = customerID;
	}
	
}
