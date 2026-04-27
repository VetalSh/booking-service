package com.epam.booking_service.domain;

import com.epam.booking_service.db.BookingEntity;
import com.epam.booking_service.db.BookingRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class BookingService {
    private final BookingRepository repository;
    private final BookingMapper mapper;
    private final BookingKafkaProducer bookingKafkaProducer;

    public BookingService(BookingRepository repository, BookingMapper mapper, BookingKafkaProducer bookingKafkaProducer) {
        this.repository = repository;
        this.mapper = mapper;
        this.bookingKafkaProducer = bookingKafkaProducer;
    }

    public Booking getBookingById(Long id) {
        BookingEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Not found Booking by id = " + id
                ));
        return mapper.toDomain(entity);
    }

    public List<Booking> searchAllByFilter(
            BookingSearchFilter filter
    ) {
        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null ? filter.pageNumber() : 0;
        var pageable = Pageable.ofSize(pageSize).withPage(pageNumber);

        List<BookingEntity> BookingEntities = repository.searchAllByFilter(
                filter.roomId(),
                filter.userId(),
                pageable);

        return BookingEntities.stream()
//                .map(entity -> mapper.toDomain(entity))
                .map(mapper::toDomain)
                .toList();
    }

    public Booking createBooking(Booking BookingToCreate) {
        if (BookingToCreate.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }
        if (BookingToCreate.endDate().isBefore(BookingToCreate.startDate())) {
            throw new IllegalArgumentException("Start date must be at least 1 day earlier than end date");
        }

        var entityToSave = mapper.toEntity(BookingToCreate);
        entityToSave.setId(null);
        entityToSave.setStatus(BookingStatus.PENDING);

        var savedEntity = repository.save(entityToSave);
        Booking savedBooking = mapper.toDomain(savedEntity);
        // send to Kafka
        bookingKafkaProducer.sendBookingToKafka(savedBooking);
        return savedBooking;
    }

    public Booking updateBooking(Long id, Booking BookingToUpdate) {
        BookingEntity entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found Booking by id = " + id));

        if (entity.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Cannot modify Booking: status=" + entity.getStatus());
        }
        if (BookingToUpdate.endDate().isBefore(BookingToUpdate.startDate())) {
            throw new IllegalArgumentException("Start date must be at least 1 day earlier than end date");
        }

        var BookingToSave = mapper.toEntity(BookingToUpdate);
        BookingToSave.setId(entity.getId());
        BookingToSave.setStatus(BookingStatus.PENDING);

        var updatedBooking = repository.save(BookingToSave);
        return mapper.toDomain(updatedBooking);
    }

    @Transactional
    public void cancelBooking(Long id) {
        var Booking = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found Booking by id = " + id));
        if (Booking.getStatus().equals(BookingStatus.CANCELLED)) {
            throw new IllegalStateException("Booking is already cancelled");
        }
        if (Booking.getStatus().equals(BookingStatus.APPROVED)) {
            throw new IllegalStateException("Cannot cancel approved Booking. Contact with manager please");
        }
        repository.setStatus(id, BookingStatus.CANCELLED);
        log.info("Successfully canceled Booking: id={}", id);
    }

    public Booking approveBooking(Long id) {
        BookingEntity BookingEntity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Not found Booking by id = " + id));

        if (BookingEntity.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Cannot approve Booking: status=" + BookingEntity.getStatus());
        }
        var conflict = isBookingConflict(
                BookingEntity.getRoomId(),
                BookingEntity.getStartDate(),
                BookingEntity.getEndDate()
        );
        if (conflict) {
            throw new IllegalArgumentException("Cannot approve Booking because of conflict");
        }

        BookingEntity.setStatus(BookingStatus.APPROVED);
        repository.save(BookingEntity);

        return mapper.toDomain(BookingEntity);
    }

    private boolean isBookingConflict(
            Long roomId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        List<Long> conflictIds = repository.findConflictBookingIds(
                roomId,
                startDate,
                endDate,
                BookingStatus.APPROVED
        );
        if (conflictIds.isEmpty()) {
            return false;
        }
        log.info("Found conflict Booking: conflictIds={}", conflictIds);
        return true;
    }
}
