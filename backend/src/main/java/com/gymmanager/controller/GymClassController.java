package com.gymmanager.controller;

import com.gymmanager.dto.BookingResponse;
import com.gymmanager.dto.GymClassRequest;
import com.gymmanager.dto.GymClassResponse;
import com.gymmanager.service.BookingService;
import com.gymmanager.service.GymClassService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@Tag(name = "Clases")
public class GymClassController {

    private final GymClassService service;
    private final BookingService bookingService;

    public GymClassController(GymClassService service, BookingService bookingService) {
        this.service = service;
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<GymClassResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public GymClassResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/bookings")
    public List<BookingResponse> bookings(@PathVariable Long id) {
        service.findById(id);
        return bookingService.findByClass(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GymClassResponse create(@Valid @RequestBody GymClassRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public GymClassResponse update(@PathVariable Long id, @Valid @RequestBody GymClassRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
