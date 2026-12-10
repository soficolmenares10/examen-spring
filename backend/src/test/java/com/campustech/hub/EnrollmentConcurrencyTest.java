package com.campustech.hub;

import static org.assertj.core.api.Assertions.assertThat;

import com.campustech.hub.exception.DuplicateEnrollmentException;
import com.campustech.hub.exception.WorkshopFullException;
import com.campustech.hub.model.Role;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.service.EnrollmentService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba clave de Sofía: varias inscripciones simultáneas por los últimos cupos.
 * No usa @Transactional a propósito: cada hilo debe abrir y confirmar su propia
 * transacción, como pasaría con solicitudes HTTP reales.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:campustech-concurrency;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "jwt.secret=campustech-integration-test-key-32-bytes",
        "app.admin.name=Administrador",
        "app.admin.email=admin@example.test",
        "app.admin.password=test-admin-password"
})
class EnrollmentConcurrencyTest {

    @Autowired
    EnrollmentService enrollmentService;
    @Autowired
    EnrollmentRepository enrollments;
    @Autowired
    WorkshopRepository workshops;
    @Autowired
    UserRepository users;

    @Test
    void onlyOneRequestWinsTheLastSpot() throws Exception {
        Workshop workshop = createWorkshop(1);
        List<String> emails = createUsers(8);

        List<Throwable> results = enrollAtTheSameTime(workshop.getId(), emails);

        assertThat(results.stream().filter(r -> r == null)).hasSize(1);
        assertThat(results.stream().filter(r -> r != null))
                .hasSize(7)
                .allMatch(r -> r instanceof WorkshopFullException);
        assertThat(enrollments.countByWorkshopId(workshop.getId())).isEqualTo(1);
    }

    @Test
    void neverExceedsCapacityWithSeveralSpots() throws Exception {
        Workshop workshop = createWorkshop(3);
        List<String> emails = createUsers(8);

        List<Throwable> results = enrollAtTheSameTime(workshop.getId(), emails);

        assertThat(results.stream().filter(r -> r == null)).hasSize(3);
        assertThat(results.stream().filter(r -> r != null))
                .hasSize(5)
                .allMatch(r -> r instanceof WorkshopFullException);
        assertThat(enrollments.countByWorkshopId(workshop.getId())).isEqualTo(3);
    }

    @Test
    void sameUserCannotEnrollTwiceAtTheSameTime() throws Exception {
        Workshop workshop = createWorkshop(5);
        String email = createUsers(1).get(0);

        List<Throwable> results = enrollAtTheSameTime(workshop.getId(), List.of(email, email));

        assertThat(results.stream().filter(r -> r == null)).hasSize(1);
        assertThat(results.stream().filter(r -> r != null))
                .hasSize(1)
                .allMatch(r -> r instanceof DuplicateEnrollmentException);
        assertThat(enrollments.countByWorkshopId(workshop.getId())).isEqualTo(1);
    }

    /** Lanza todas las inscripciones a la vez. Devuelve null si tuvo éxito o la excepción si falló. */
    private List<Throwable> enrollAtTheSameTime(Long workshopId, List<String> emails) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(emails.size());
        CountDownLatch ready = new CountDownLatch(emails.size());
        CountDownLatch go = new CountDownLatch(1);
        List<Future<Throwable>> futures = new ArrayList<>();
        try {
            for (String email : emails) {
                Callable<Throwable> task = () -> {
                    ready.countDown();
                    go.await();
                    try {
                        enrollmentService.enroll(workshopId, email);
                        return null;
                    } catch (Throwable t) {
                        return t;
                    }
                };
                futures.add(pool.submit(task));
            }
            ready.await(10, TimeUnit.SECONDS);
            go.countDown();

            List<Throwable> results = new ArrayList<>();
            for (Future<Throwable> future : futures) {
                results.add(future.get(30, TimeUnit.SECONDS));
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }

    private Workshop createWorkshop(int capacity) {
        Workshop workshop = new Workshop();
        workshop.setTitle("Taller de concurrencia " + UUID.randomUUID());
        workshop.setDescription("Prueba de cupos");
        workshop.setCategory("Pruebas");
        workshop.setStartDate(LocalDateTime.now().plusDays(30));
        workshop.setMaxCapacity(capacity);
        return workshops.save(workshop);
    }

    private List<String> createUsers(int count) {
        List<String> emails = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String email = "concurrency-" + UUID.randomUUID() + "@example.test";
            users.save(new User("Usuario " + i, email, "hash-de-prueba", Role.USER));
            emails.add(email);
        }
        return emails;
    }
}
