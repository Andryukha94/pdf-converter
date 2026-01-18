package com.example.pdfconverter.config;

import com.example.pdfconverter.exception.MinioUnavailableException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorHandlingConfig {

    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        FixedBackOff backOff = new FixedBackOff(2000L, 5L);
        DefaultErrorHandler handler = new DefaultErrorHandler(backOff);
        handler.addRetryableExceptions(MinioUnavailableException.class);
        return handler;
    }
}
