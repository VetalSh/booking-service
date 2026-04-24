package com.epam.booking_service.api;

import com.epam.booking_service.domain.Booking;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BookingKafkaProducer {

    private final KafkaTemplate<String, Booking> kafkaTemplate;

    public BookingKafkaProducer(KafkaTemplate<String, Booking> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendBookingToKafka(Booking booking) {
        kafkaTemplate.send("bookings", booking);
        log.info("Sent booking to Kafka: {}", booking);
    }
}
