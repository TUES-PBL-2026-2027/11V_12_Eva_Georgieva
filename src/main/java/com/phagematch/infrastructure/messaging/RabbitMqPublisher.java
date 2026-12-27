package com.phagematch.infrastructure.messaging;

import com.phagematch.application.common.interfaces.AnalyzeRequestMessage;
import com.phagematch.application.common.interfaces.MessagePublisher;
import com.phagematch.worker.config.RabbitMqConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class RabbitMqPublisher implements MessagePublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMqPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publishAnalyzeRequest(AnalyzeRequestMessage message) {
        Objects.requireNonNull(message, "message must not be null.");
        rabbitTemplate.convertAndSend(RabbitMqConfig.PHAGE_ANALYSIS_QUEUE, message);
    }
}
