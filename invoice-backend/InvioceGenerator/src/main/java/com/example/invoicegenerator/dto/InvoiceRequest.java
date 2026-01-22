package com.example.invoicegenerator.dto;

import java.util.List;

import com.example.invoicegenerator.model.CompanyDetails;
import com.example.invoicegenerator.model.CustomerDetails;
import com.example.invoicegenerator.model.InvoiceItems;

public class InvoiceRequest {
	private CompanyDetails companyDetails;
	private CustomerDetails customerDetails;
	private List<InvoiceItems> items;

	public CompanyDetails getCompanyDetails() {
		return companyDetails;
	}

	public void setCompanyDetails(CompanyDetails companyDetails) {
		this.companyDetails = companyDetails;
	}

	public CustomerDetails getCustomerDetails() {
		return customerDetails;
	}

	public void setCustomerDetails(CustomerDetails customerDetails) {
		this.customerDetails = customerDetails;
	}

	public List<InvoiceItems> getItems() {
		return items;
	}

	public void setItems(List<InvoiceItems> items) {
		this.items = items;
	}
}