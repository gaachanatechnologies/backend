package com.madda.quotation.mapper;

import org.mapstruct.Mapper;

import com.madda.quotation.dto.QuotationDto;
import com.madda.quotation.model.Quotation;

@Mapper(componentModel = "spring")
public interface QuotationMapper {
    QuotationDto toDto(Quotation quotation);

    Quotation toEntity(QuotationDto quotationDto);
}
