package com.example.pdfconverter.kafka;

import com.example.pdfconverter.dto.ConvertRequestEvent;
import com.example.pdfconverter.dto.ConvertResultEvent;
import com.example.pdfconverter.exception.MinioUnavailableException;
import com.example.pdfconverter.service.ConverterManager;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConvertListener {

    private final ConverterManager manager;
    private final ConvertResultPublisher publisher;

    @KafkaListener(
            topics = "${app.kafka.input-topic}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onMessage(ConvertRequestEvent event) {

        try {
            ConvertResultEvent result = manager.process(event);

            if (ConvertResultEvent.STATUS_SUCCESS.equals(result.getStatus())) {
                publisher.publishSuccess(result);
            } else {
                publisher.publishError(result);
            }

        } catch (MinioUnavailableException e) {
            throw e;

        } catch (Exception e) {
            ConvertResultEvent failed = ConvertResultEvent.builder()
                    .correlationId(event.getCorrelationId())
                    .bucket(event.getBucket())
                    .objectKey(event.getObjectKey())
                    .status(ConvertResultEvent.STATUS_FAILED)
                    .error(e.getClass().getSimpleName())
                    .build();

            publisher.publishError(failed);
        }
    }
}