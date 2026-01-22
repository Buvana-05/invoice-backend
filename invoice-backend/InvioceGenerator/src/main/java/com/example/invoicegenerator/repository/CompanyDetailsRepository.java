package com.example.invoicegenerator.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.example.invoicegenerator.model.CompanyDetails;

public interface CompanyDetailsRepository extends MongoRepository<CompanyDetails, String>{

}
