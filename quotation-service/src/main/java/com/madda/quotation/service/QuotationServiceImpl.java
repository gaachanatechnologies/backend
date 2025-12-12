package com.madda.quotation.service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.madda.quotation.dto.CreateQuotationRequest;
import com.madda.quotation.dto.QuotationDto;
import com.madda.quotation.dto.RFQDto;
import com.madda.quotation.exception.InvalidQuotationStatusException;
import com.madda.quotation.exception.QuotationNotFoundException;
import com.madda.quotation.feign.RFQClient;
import com.madda.quotation.mapper.QuotationMapper;
import com.madda.quotation.model.Quotation;
import com.madda.quotation.model.QuotationStatus;
import com.madda.quotation.repository.QuotationRepository;

@Service
public class QuotationServiceImpl implements QuotationService {

    @Autowired
    private QuotationRepository quotationRepository;

    @Autowired
    private QuotationMapper quotationMapper;

    @Autowired
    private RFQClient rfqClient;

    @Override
    public QuotationDto createQuotation(CreateQuotationRequest createQuotationRequest) {
        String supplierId = SecurityContextHolder.getContext().getAuthentication().getName();

        RFQDto rfq = rfqClient.getRFQById(createQuotationRequest.getRfqId());
        if (rfq == null || !rfq.getStatus().equals("PUBLISHED") || rfq.getDeadline().isBefore(Instant.now())) {
            throw new InvalidQuotationStatusException("RFQ is not active.");
        }

        Quotation quotation = new Quotation();
        quotation.setRfqId(createQuotationRequest.getRfqId());
        quotation.setSupplierId(supplierId);
        quotation.setPrice(createQuotationRequest.getPrice());
        quotation.setCurrency(createQuotationRequest.getCurrency());
        quotation.setNotes(createQuotationRequest.getNotes());
        quotation.setAttachments(createQuotationRequest.getAttachments());

        quotation = quotationRepository.save(quotation);

        return quotationMapper.toDto(quotation);
    }

    @Override
    public List<QuotationDto> getQuotationsByRfqId(String rfqId) {
        return quotationRepository.findByRfqId(rfqId).stream()
                .map(quotationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuotationDto> getQuotationsBySupplierId(String supplierId) {
        return quotationRepository.findBySupplierId(supplierId).stream()
                .map(quotationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public QuotationDto acceptQuotation(String id) {
        Quotation quotation = quotationRepository.findById(id)
                .orElseThrow(() -> new QuotationNotFoundException("Quotation not found with id: " + id));
        quotation.setStatus(QuotationStatus.ACCEPTED);
        quotation = quotationRepository.save(quotation);
        return quotationMapper.toDto(quotation);
    }

    @Override
    public QuotationDto rejectQuotation(String id) {
        Quotation quotation = quotationRepository.findById(id)
                .orElseThrow(() -> new QuotationNotFoundException("Quotation not found with id: " + id));
        quotation.setStatus(QuotationStatus.REJECTED);
        quotation = quotationRepository.save(quotation);
        return quotationMapper.toDto(quotation);
    }
}
