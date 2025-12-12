package com.madda.quotation.dto;

import java.time.Instant;

import lombok.Data;

@Data
public class RFQDto {
    private String id;
    private String status;
    private Instant deadline;
}
