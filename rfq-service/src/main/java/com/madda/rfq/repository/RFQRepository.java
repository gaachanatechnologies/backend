package com.madda.rfq.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.madda.rfq.model.RFQ;
import com.madda.rfq.model.RFQStatus;

@Repository
public interface RFQRepository extends MongoRepository<RFQ, String> {
    Page<RFQ> findByUserId(String userId, Pageable pageable);

    Page<RFQ> findByStatus(RFQStatus status, Pageable pageable);

    @Query("{'status': ?0, 'category': ?1, 'subCategory': ?2, 'deadline': {$gte: ?3}, 'estimatedBudget': {$gte: ?4, $lte: ?5}, 'title': {$regex: ?6, $options: 'i'}}")
    Page<RFQ> search(RFQStatus status, String category, String subCategory, String deadline, Double minBudget,
            Double maxBudget, String search, Pageable pageable);
}
