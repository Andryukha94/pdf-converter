package com.example.pdfconverter.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConvertRequestEvent {
    private String bucket;
    private String objectKey;
    private String correlationId;
}