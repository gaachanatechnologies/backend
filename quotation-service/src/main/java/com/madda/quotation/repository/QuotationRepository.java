package com.madda.quotation.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.madda.quotation.model.Quotation;

@Repository
public interface QuotationRepository extends MongoRepository<Quotation, String> {
    List<Quotation> findByRfqId(String rfqId);

    List<Quotation> findBySupplierId(String supplierId);
}
