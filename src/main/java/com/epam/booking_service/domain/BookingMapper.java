package com.epam.booking_service.domain;

import com.epam.booking_service.db.BookingEntity;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {
    public Booking toDomain(BookingEntity entity) {
        return new Booking(
                entity.getId(),
                entity.getUserId(),
                entity.getRoomId(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getStatus()
        );
    }

    public BookingEntity toEntity(Booking booking) {
        return new BookingEntity(
                booking.id(),
                booking.userId(),
                booking.roomId(),
                booking.startDate(),
                booking.endDate(),
                booking.status()
        );
    }
}
