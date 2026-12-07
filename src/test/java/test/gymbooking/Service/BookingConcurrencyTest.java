package test.gymbooking.Service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import test.gymbooking.objects.booking;
import test.gymbooking.objects.schedule;
import test.gymbooking.objects.trainer;
import test.gymbooking.objects.users;
import test.gymbooking.repository.BookingRepository;
import test.gymbooking.repository.ScheduleRepository;
import test.gymbooking.repository.TrainerRepository;
import test.gymbooking.repository.UserRepository;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BookingConcurrencyTest {

    private static final int VIRTUAL_USERS = 50;

    @Autowired
    private bookingServices bookingService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void onlyOneOfFiftyConcurrentRequestsCanBookTheSameSchedule() throws Exception {
        users user = userRepository.save(new users(
                null,
                "Concurrency test",
                "b" + UUID.randomUUID().toString().substring(0, 8) + "@x.co",
                "unused",
                new Date(System.currentTimeMillis()),
                "USER"
        ));
        trainer trainer = trainerRepository.save(new trainer(null, user.getId(), "test", 0));
        schedule schedule = scheduleRepository.save(new schedule(
                trainer.getId(),
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(1),
                "available"
        ));

        ExecutorService executor = Executors.newFixedThreadPool(VIRTUAL_USERS);
        CountDownLatch ready = new CountDownLatch(VIRTUAL_USERS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>(VIRTUAL_USERS);

        try {
            for (int i = 0; i < VIRTUAL_USERS; i++) {
                results.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(30, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting for concurrent start");
                    }

                    try {
                        bookingService.createBooking(user.getId(), schedule.getId());
                        return true;
                    } catch (IllegalStateException expectedBookingConflict) {
                        return false;
                    }
                }));
            }

            assertThat(ready.await(30, TimeUnit.SECONDS))
                    .as("all booking workers are ready before the start signal")
                    .isTrue();
            start.countDown();

            int successfulBookings = 0;
            for (Future<Boolean> result : results) {
                if (result.get(60, TimeUnit.SECONDS)) {
                    successfulBookings++;
                }
            }

            assertThat(successfulBookings).isEqualTo(1);
            List<booking> savedBookings = bookingRepository
                    .findByScheduleId(schedule.getId(), PageRequest.of(0, VIRTUAL_USERS))
                    .getContent();
            assertThat(savedBookings).hasSize(1);
            assertThat(savedBookings.get(0).getStatus()).isEqualTo("confirmed");
            assertThat(scheduleRepository.findById(schedule.getId()))
                    .get()
                    .extracting(slot -> slot.getStatus())
                    .isEqualTo("booked");
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertThat(executor.awaitTermination(30, TimeUnit.SECONDS))
                    .as("booking workers terminate")
                    .isTrue();

            bookingRepository.deleteAll(
                    bookingRepository.findByScheduleId(schedule.getId(), PageRequest.of(0, VIRTUAL_USERS))
                            .getContent()
            );
            scheduleRepository.delete(schedule);
            trainerRepository.delete(trainer);
            userRepository.delete(user);
        }
    }
}
