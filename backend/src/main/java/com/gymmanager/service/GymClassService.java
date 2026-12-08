package com.gymmanager.service;

import com.gymmanager.dto.GymClassRequest;
import com.gymmanager.dto.GymClassResponse;
import com.gymmanager.exception.ConflictException;
import com.gymmanager.exception.NotFoundException;
import com.gymmanager.model.GymClass;
import com.gymmanager.repository.BookingRepository;
import com.gymmanager.repository.GymClassRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GymClassService {

    private final GymClassRepository classes;
    private final BookingRepository bookings;

    public GymClassService(GymClassRepository classes, BookingRepository bookings) {
        this.classes = classes;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<GymClassResponse> findAll() {
        return classes.findAllByOrderByScheduledAtAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public GymClassResponse findById(Long id) {
        return toResponse(getOrThrow(id));
    }

    public GymClassResponse create(GymClassRequest request) {
        GymClass gymClass = new GymClass();
        apply(gymClass, request);
        return toResponse(classes.save(gymClass));
    }

    public GymClassResponse update(Long id, GymClassRequest request) {
        GymClass gymClass = getOrThrow(id);
        long booked = bookings.countByGymClassId(id);
        if (request.capacity() < booked) {
            throw new ConflictException("La capacidad no puede ser menor que las reservas actuales (" + booked + ")");
        }
        apply(gymClass, request);
        return toResponse(classes.save(gymClass));
    }

    public void delete(Long id) {
        GymClass gymClass = getOrThrow(id);
        bookings.deleteByGymClassId(id);
        classes.delete(gymClass);
    }

    private GymClass getOrThrow(Long id) {
        return classes.findById(id)
                .orElseThrow(() -> new NotFoundException("Clase no encontrada: " + id));
    }

    private GymClassResponse toResponse(GymClass gymClass) {
        return GymClassResponse.from(gymClass, bookings.countByGymClassId(gymClass.getId()));
    }

    private void apply(GymClass gymClass, GymClassRequest request) {
        gymClass.setName(request.name().trim());
        gymClass.setDescription(request.description());
        gymClass.setInstructor(request.instructor().trim());
        gymClass.setCapacity(request.capacity());
        gymClass.setScheduledAt(request.scheduledAt());
    }
}
