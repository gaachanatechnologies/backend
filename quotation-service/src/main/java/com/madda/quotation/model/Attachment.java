package com.madda.quotation.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class Attachment {
    @NotBlank
    private String fileName;

    @NotBlank
    private String fileType;

    @NotBlank
    private String url;
}
