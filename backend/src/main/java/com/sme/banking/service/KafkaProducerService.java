package com.sme.banking.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void publishTransactionSuccess(String message) {
        kafkaTemplate.send("transaction-success", message);
    }

    public void publishTransactionFailure(String message) {
        kafkaTemplate.send("transaction-failure", message);
    }

    public void publishFraudAlert(String message) {
        kafkaTemplate.send("fraud-alert", message);
    }
}
