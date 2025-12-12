package com.madda.quotation.dto;

import java.math.BigDecimal;
import java.util.List;

import com.madda.quotation.model.Attachment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateQuotationRequest {
    @NotBlank
    private String rfqId;

    @NotNull
    @Positive
    private BigDecimal price;

    @NotBlank
    private String currency;

    private String notes;

    @Valid
    private List<Attachment> attachments;
}
