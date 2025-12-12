package com.madda.quotation.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
@Document(collection = "quotations")
public class Quotation {

    @Id
    private String id;

    @NotBlank
    private String rfqId;

    @NotBlank
    private String supplierId;

    @NotNull
    @Positive
    private BigDecimal price;

    @NotBlank
    private String currency;

    private String notes;

    private List<Attachment> attachments;

    @NotNull
    private QuotationStatus status = QuotationStatus.SUBMITTED;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
