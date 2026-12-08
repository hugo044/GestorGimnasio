package com.gymmanager.service;

import com.gymmanager.dto.MemberRequest;
import com.gymmanager.dto.MemberResponse;
import com.gymmanager.exception.ConflictException;
import com.gymmanager.exception.NotFoundException;
import com.gymmanager.model.Member;
import com.gymmanager.repository.BookingRepository;
import com.gymmanager.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository members;
    private final BookingRepository bookings;

    public MemberService(MemberRepository members, BookingRepository bookings) {
        this.members = members;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> findAll() {
        return members.findAll().stream().map(MemberResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MemberResponse findById(Long id) {
        return MemberResponse.from(getOrThrow(id));
    }

    public MemberResponse create(MemberRequest request) {
        if (members.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Ya existe un socio con el email " + request.email());
        }
        Member member = new Member();
        apply(member, request);
        return MemberResponse.from(members.save(member));
    }

    public MemberResponse update(Long id, MemberRequest request) {
        Member member = getOrThrow(id);
        if (members.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new ConflictException("Ya existe otro socio con el email " + request.email());
        }
        apply(member, request);
        return MemberResponse.from(members.save(member));
    }

    public void delete(Long id) {
        Member member = getOrThrow(id);
        bookings.deleteByMemberId(id);
        members.delete(member);
    }

    private Member getOrThrow(Long id) {
        return members.findById(id)
                .orElseThrow(() -> new NotFoundException("Socio no encontrado: " + id));
    }

    private void apply(Member member, MemberRequest request) {
        member.setName(request.name().trim());
        member.setEmail(request.email().trim());
        member.setPhone(request.phone());
        if (request.active() != null) {
            member.setActive(request.active());
        }
    }
}
