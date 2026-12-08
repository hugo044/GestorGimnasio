package com.gymmanager.service;

import com.gymmanager.dto.BookingRequest;
import com.gymmanager.dto.BookingResponse;
import com.gymmanager.exception.ConflictException;
import com.gymmanager.exception.NotFoundException;
import com.gymmanager.model.Booking;
import com.gymmanager.model.GymClass;
import com.gymmanager.model.Member;
import com.gymmanager.repository.BookingRepository;
import com.gymmanager.repository.GymClassRepository;
import com.gymmanager.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookings;
    private final MemberRepository members;
    private final GymClassRepository classes;

    public BookingService(BookingRepository bookings, MemberRepository members, GymClassRepository classes) {
        this.bookings = bookings;
        this.members = members;
        this.classes = classes;
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findAll() {
        return bookings.findAll().stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findByMember(Long memberId) {
        return bookings.findByMemberId(memberId).stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> findByClass(Long classId) {
        return bookings.findByGymClassId(classId).stream().map(BookingResponse::from).toList();
    }

    /**
     * Reglas de negocio: el socio debe existir y estar activo, no puede reservar dos veces
     * la misma clase y la clase no puede superar su aforo.
     */
    public BookingResponse book(BookingRequest request) {
        Member member = members.findById(request.memberId())
                .orElseThrow(() -> new NotFoundException("Socio no encontrado: " + request.memberId()));
        GymClass gymClass = classes.findById(request.classId())
                .orElseThrow(() -> new NotFoundException("Clase no encontrada: " + request.classId()));

        if (!member.isActive()) {
            throw new ConflictException("El socio " + member.getName() + " está dado de baja");
        }
        if (bookings.existsByMemberIdAndGymClassId(member.getId(), gymClass.getId())) {
            throw new ConflictException("El socio ya tiene reserva en esta clase");
        }
        if (bookings.countByGymClassId(gymClass.getId()) >= gymClass.getCapacity()) {
            throw new ConflictException("La clase " + gymClass.getName() + " está completa");
        }

        Booking booking = new Booking();
        booking.setMember(member);
        booking.setGymClass(gymClass);
        return BookingResponse.from(bookings.save(booking));
    }

    public void cancel(Long id) {
        if (!bookings.existsById(id)) {
            throw new NotFoundException("Reserva no encontrada: " + id);
        }
        bookings.deleteById(id);
    }
}
