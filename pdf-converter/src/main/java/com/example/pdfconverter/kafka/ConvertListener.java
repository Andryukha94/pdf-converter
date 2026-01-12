package com.example.pdfconverter.kafka;

import com.example.pdfconverter.dto.ConvertRequestEvent;
import com.example.pdfconverter.dto.ConvertResultEvent;
import com.example.pdfconverter.service.ConverterOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ConvertListener {

    private final ConverterOrchestrator orchestrator;
    private final ConvertResultPublisher publisher;

    @KafkaListener(
            topics = "${app.kafka.input-topic}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onMessage(ConvertRequestEvent event) {
        ConvertResultEvent result = orchestrator.process(event);
        publisher.publish(result);
    }
}