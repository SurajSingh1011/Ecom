package com.example.invoice_service.config;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.util.backoff.ExponentialBackOff;

@Configuration
public class KafkaConsumerConfig {

    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {

        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (ConsumerRecord<?, ?> record, Exception ex) ->
                                new TopicPartition("order-placed-dlq", record.partition())
                );

        ExponentialBackOff backOff = new ExponentialBackOff();
        backOff.setInitialInterval(1000); // 1s
        backOff.setMultiplier(2);
        backOff.setMaxInterval(5000);     // 5s
        backOff.setMaxElapsedTime(15000);   // 🔥 retry limit

        DefaultErrorHandler errorHandler =
                new DefaultErrorHandler(recoverer, backOff);

        errorHandler.setCommitRecovered(true); // 🔥 THIS FIXES THE LOOP

        // Kafka do not retry if this exception is raised
        errorHandler.addNotRetryableExceptions(IllegalStateException.class);

        errorHandler.setRetryListeners((record, ex, deliveryAttempt) ->
                System.out.println(
                        "Retry attempt " + deliveryAttempt +
                                " for orderId=" + record.key()
                )
        );

        return errorHandler;
    }
}

