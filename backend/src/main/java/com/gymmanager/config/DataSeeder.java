package com.gymmanager.config;

import com.gymmanager.model.GymClass;
import com.gymmanager.model.Member;
import com.gymmanager.repository.GymClassRepository;
import com.gymmanager.repository.MemberRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;

/** Carga datos de ejemplo la primera vez que arranca con la base de datos vacía. */
@Component
@ConditionalOnProperty(name = "gym.seed", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final MemberRepository members;
    private final GymClassRepository classes;

    public DataSeeder(MemberRepository members, GymClassRepository classes) {
        this.members = members;
        this.classes = classes;
    }

    @Override
    public void run(String... args) {
        if (members.count() > 0 || classes.count() > 0) {
            return;
        }
        members.save(member("Laura Gómez", "laura@example.com", "600111222", true));
        members.save(member("Carlos Ruiz", "carlos@example.com", "600333444", true));
        members.save(member("Marta Soler", "marta@example.com", "600555666", false));

        LocalDateTime tomorrow = LocalDateTime.of(java.time.LocalDate.now().plusDays(1), LocalTime.of(18, 0));
        classes.save(gymClass("Spinning", "Ciclo indoor de alta intensidad", "Andrea", 12, tomorrow));
        classes.save(gymClass("Yoga", "Yoga para todos los niveles", "Pablo", 15, tomorrow.plusHours(2)));
        classes.save(gymClass("Crossfit", "Entrenamiento funcional", "Sergio", 8, tomorrow.plusDays(1)));
    }

    private Member member(String name, String email, String phone, boolean active) {
        Member m = new Member();
        m.setName(name);
        m.setEmail(email);
        m.setPhone(phone);
        m.setActive(active);
        return m;
    }

    private GymClass gymClass(String name, String description, String instructor, int capacity, LocalDateTime at) {
        GymClass c = new GymClass();
        c.setName(name);
        c.setDescription(description);
        c.setInstructor(instructor);
        c.setCapacity(capacity);
        c.setScheduledAt(at);
        return c;
    }
}
