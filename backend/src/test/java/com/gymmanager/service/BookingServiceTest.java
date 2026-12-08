package com.gymmanager.service;

import com.gymmanager.dto.BookingRequest;
import com.gymmanager.dto.BookingResponse;
import com.gymmanager.exception.ConflictException;
import com.gymmanager.exception.NotFoundException;
import com.gymmanager.model.GymClass;
import com.gymmanager.model.Member;
import com.gymmanager.repository.GymClassRepository;
import com.gymmanager.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class BookingServiceTest {

    @Autowired BookingService bookingService;
    @Autowired MemberRepository members;
    @Autowired GymClassRepository classes;

    @Test
    void bookCreatesReservation() {
        Member member = saveMember("a@test.com", true);
        GymClass gymClass = saveClass(2);

        BookingResponse response = bookingService.book(new BookingRequest(member.getId(), gymClass.getId()));

        assertThat(response.id()).isNotNull();
        assertThat(response.memberName()).isEqualTo("Socio");
        assertThat(bookingService.findByClass(gymClass.getId())).hasSize(1);
    }

    @Test
    void duplicateBookingIsRejected() {
        Member member = saveMember("b@test.com", true);
        GymClass gymClass = saveClass(5);
        bookingService.book(new BookingRequest(member.getId(), gymClass.getId()));

        assertThatThrownBy(() -> bookingService.book(new BookingRequest(member.getId(), gymClass.getId())))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("ya tiene reserva");
    }

    @Test
    void fullClassIsRejected() {
        GymClass gymClass = saveClass(1);
        Member first = saveMember("c1@test.com", true);
        Member second = saveMember("c2@test.com", true);
        bookingService.book(new BookingRequest(first.getId(), gymClass.getId()));

        assertThatThrownBy(() -> bookingService.book(new BookingRequest(second.getId(), gymClass.getId())))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("completa");
    }

    @Test
    void inactiveMemberCannotBook() {
        Member member = saveMember("d@test.com", false);
        GymClass gymClass = saveClass(5);

        assertThatThrownBy(() -> bookingService.book(new BookingRequest(member.getId(), gymClass.getId())))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("baja");
    }

    @Test
    void unknownMemberIsNotFound() {
        GymClass gymClass = saveClass(5);

        assertThatThrownBy(() -> bookingService.book(new BookingRequest(9999L, gymClass.getId())))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancelFreesTheSeat() {
        GymClass gymClass = saveClass(1);
        Member first = saveMember("e1@test.com", true);
        Member second = saveMember("e2@test.com", true);
        BookingResponse booking = bookingService.book(new BookingRequest(first.getId(), gymClass.getId()));

        bookingService.cancel(booking.id());
        BookingResponse again = bookingService.book(new BookingRequest(second.getId(), gymClass.getId()));

        assertThat(again.memberId()).isEqualTo(second.getId());
    }

    private Member saveMember(String email, boolean active) {
        Member m = new Member();
        m.setName("Socio");
        m.setEmail(email);
        m.setActive(active);
        return members.save(m);
    }

    private GymClass saveClass(int capacity) {
        GymClass c = new GymClass();
        c.setName("Pilates");
        c.setInstructor("Ana");
        c.setCapacity(capacity);
        c.setScheduledAt(LocalDateTime.now().plusDays(1));
        return classes.save(c);
    }
}
