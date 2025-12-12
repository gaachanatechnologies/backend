package com.madda.quotation.service;

import java.util.List;

import com.madda.quotation.dto.CreateQuotationRequest;
import com.madda.quotation.dto.QuotationDto;

public interface QuotationService {
    QuotationDto createQuotation(CreateQuotationRequest createQuotationRequest);

    List<QuotationDto> getQuotationsByRfqId(String rfqId);

    List<QuotationDto> getQuotationsBySupplierId(String supplierId);

    QuotationDto acceptQuotation(String id);

    QuotationDto rejectQuotation(String id);
}
