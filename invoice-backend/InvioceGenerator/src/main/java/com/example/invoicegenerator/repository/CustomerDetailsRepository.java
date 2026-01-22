package com.example.invoicegenerator.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.invoicegenerator.model.CustomerDetails;

public interface CustomerDetailsRepository extends MongoRepository<CustomerDetails, String>{

}
