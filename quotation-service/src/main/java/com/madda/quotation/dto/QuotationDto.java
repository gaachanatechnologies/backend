package com.madda.quotation.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.madda.quotation.model.Attachment;
import com.madda.quotation.model.QuotationStatus;

import lombok.Data;

@Data
public class QuotationDto {
    private String id;
    private String rfqId;
    private String supplierId;
    private BigDecimal price;
    private String currency;
    private String notes;
    private List<Attachment> attachments;
    private QuotationStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
