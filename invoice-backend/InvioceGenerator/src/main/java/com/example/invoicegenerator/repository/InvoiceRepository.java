package com.example.invoicegenerator.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.example.invoicegenerator.model.Invoice;

public interface InvoiceRepository extends MongoRepository<Invoice, String>{
	
}
