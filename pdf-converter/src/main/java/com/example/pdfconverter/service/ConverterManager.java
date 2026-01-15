package com.example.pdfconverter.service;

import com.example.pdfconverter.dto.ConvertRequestEvent;
import com.example.pdfconverter.dto.ConvertResultEvent;
import com.example.pdfconverter.exception.MinioUnavailableException;
import com.example.pdfconverter.storage.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConverterManager {

    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private final StorageService storageService;
    private final PdfConversionService pdfConversionService;

    @Value("${app.storage.outputBucket:outgoing}")
    private String outputBucket;

    public ConvertResultEvent process(ConvertRequestEvent event) {
        String outputKey = buildOutputKey(event.getObjectKey());

        log.info(
                "Конвертация файла запущена: bucket={}, objectKey={}, outputBucket={}, outputKey={}, correlationId={}",
                event.getBucket(), event.getObjectKey(), outputBucket, outputKey, event.getCorrelationId()
        );

        try {
            if (storageService.exists(outputBucket, outputKey)) {
                log.info(
                        "Конвертация файла завершена: результат уже существует: outputBucket={}, outputKey={}, correlationId={}",
                        outputBucket, outputKey, event.getCorrelationId()
                );

                return ConvertResultEvent.builder()
                        .correlationId(event.getCorrelationId())
                        .bucket(outputBucket)
                        .objectKey(outputKey)
                        .status(ConvertResultEvent.STATUS_SUCCESS)
                        .error(null)
                        .build();
            }

            byte[] input = storageService.download(event.getBucket(), event.getObjectKey());
            byte[] pdf = pdfConversionService.convertToPdf(event.getObjectKey(), input);

            storageService.upload(outputBucket, outputKey, pdf, PDF_CONTENT_TYPE);

            log.info(
                    "Конвертация файла завершена успешно: outputBucket={}, outputKey={}, correlationId={}",
                    outputBucket, outputKey, event.getCorrelationId()
            );

            return ConvertResultEvent.builder()
                    .correlationId(event.getCorrelationId())
                    .bucket(outputBucket)
                    .objectKey(outputKey)
                    .status(ConvertResultEvent.STATUS_SUCCESS)
                    .error(null)
                    .build();

        } catch (MinioUnavailableException e) {
            throw e;
        } catch (Exception e) {
            log.warn(
                    "Конвертация файла завершена с ошибкой: bucket={}, objectKey={}, correlationId={}, error={}",
                    event.getBucket(), event.getObjectKey(), event.getCorrelationId(), e.getClass().getSimpleName()
            );
            return ConvertResultEvent.builder()
                    .correlationId(event.getCorrelationId())
                    .bucket(event.getBucket())
                    .objectKey(event.getObjectKey())
                    .status(ConvertResultEvent.STATUS_FAILED)
                    .error(e.getClass().getSimpleName())
                    .build();
        }
    }

    private String buildOutputKey(String inputKey) {
        String noExt = inputKey.replaceAll("\\.[^.]+$", "");
        return noExt + ".pdf";
    }
}