package com.example.invoicegenerator.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.invoicegenerator.model.InvoiceItems;

public interface InvoiceItemsRepository extends MongoRepository<InvoiceItems, String>{

}