package com.example.pdfconverter.kafka;

import com.example.pdfconverter.dto.ConvertResultEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConvertResultPublisher {

    private final KafkaTemplate<String, ConvertResultEvent> kafkaTemplate;

    @Value("${app.kafka.output-topic}")
    private String outputTopic;

    public void publish(ConvertResultEvent event) {
        kafkaTemplate.send(outputTopic, event.getCorrelationId(), event);
    }
}