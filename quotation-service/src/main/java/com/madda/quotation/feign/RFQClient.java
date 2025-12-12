package com.madda.quotation.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.madda.quotation.dto.RFQDto;

@FeignClient(name = "rfq-service", path = "/api/v1/rfqs")
public interface RFQClient {

    @GetMapping("/{id}")
    RFQDto getRFQById(@PathVariable("id") String id);
}
