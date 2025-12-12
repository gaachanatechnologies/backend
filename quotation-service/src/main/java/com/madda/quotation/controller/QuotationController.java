package com.madda.quotation.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.madda.quotation.dto.CreateQuotationRequest;
import com.madda.quotation.dto.QuotationDto;
import com.madda.quotation.service.QuotationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/quotations")
@Tag(name = "Quotation Service", description = "API for managing quotations")
public class QuotationController {

    @Autowired
    private QuotationService quotationService;

    @PostMapping
    @PreAuthorize("hasRole('SUPPLIER')")
    @Operation(summary = "Create a new quotation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Quotation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<QuotationDto> createQuotation(@Valid @RequestBody CreateQuotationRequest createQuotationRequest) {
        QuotationDto quotationDto = quotationService.createQuotation(createQuotationRequest);
        return new ResponseEntity<>(quotationDto, HttpStatus.CREATED);
    }

    @GetMapping("/rfq/{rfqId}")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Get all quotations for an RFQ")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quotations retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<List<QuotationDto>> getQuotationsByRfqId(@PathVariable("rfqId") String rfqId) {
        List<QuotationDto> quotations = quotationService.getQuotationsByRfqId(rfqId);
        return ResponseEntity.ok(quotations);
    }

    @GetMapping("/supplier/{supplierId}")
    @PreAuthorize("hasRole('SUPPLIER')")
    @Operation(summary = "Get all quotations for a supplier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quotations retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public ResponseEntity<List<QuotationDto>> getQuotationsBySupplierId(@PathVariable("supplierId") String supplierId) {
        List<QuotationDto> quotations = quotationService.getQuotationsBySupplierId(supplierId);
        return ResponseEntity.ok(quotations);
    }

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Accept a quotation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quotation accepted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Quotation not found")
    })
    public ResponseEntity<QuotationDto> acceptQuotation(@PathVariable("id") String id) {
        QuotationDto quotationDto = quotationService.acceptQuotation(id);
        return ResponseEntity.ok(quotationDto);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Reject a quotation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quotation rejected successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Quotation not found")
    })
    public ResponseEntity<QuotationDto> rejectQuotation(@PathVariable("id") String id) {
        QuotationDto quotationDto = quotationService.rejectQuotation(id);
        return ResponseEntity.ok(quotationDto);
    }
}
