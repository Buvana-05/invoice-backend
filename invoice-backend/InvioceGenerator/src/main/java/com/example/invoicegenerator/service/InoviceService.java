package com.example.invoicegenerator.service;

import com.example.invoicegenerator.dto.InvoiceRequest;
import com.example.invoicegenerator.model.Invoice;

public interface InoviceService {
	Invoice createInvoice(InvoiceRequest request);
	
	Invoice getInvoiceById(String id);
	
	Invoice updateInvoice(String id, InvoiceRequest request);

	void deleteInvoice(String id);
	
	public byte[] generateInvoicePdf(Invoice invoice);
}