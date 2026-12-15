package si.skinstructor.booking.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import si.skinstructor.booking.api.BookingApi;
import si.skinstructor.booking.model.BookingRequest;
import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.model.BookingStatus;
import si.skinstructor.booking.model.BookingStatusUpdate;

// @RestController: Spring ta razred registrira kot REST controller.
// implements BookingApi: obljubimo, da bomo implementirali vse metode iz yaml.
@RestController
public class BookingController implements BookingApi {

    // "Mock baza" v pomnilniku: ključ je ID rezervacije.
    private final Map<Long, BookingResponse> bookings = new ConcurrentHashMap<>();
    // Števec za nove ID-je (1, 2, 3, ...).
    private final AtomicLong idCounter = new AtomicLong(0);

    // Konstruktor se izvede ob zagonu: napolnimo vzorčne podatke.
    public BookingController() {
        save(1L, 1L, LocalDate.of(2026, 12, 20), "10:00", 2, BookingStatus.CONFIRMED);
        save(1L, 2L, LocalDate.of(2026, 12, 20), "14:00", 1, BookingStatus.PENDING);
        save(2L, 1L, LocalDate.of(2026, 12, 21), "09:00", 3, BookingStatus.CANCELLED);
    }

    // POST /bookings
    @Override
    public ResponseEntity<BookingResponse> createBooking(BookingRequest request) {
        // Mock preverjanje zasedenosti: isti učitelj, isti dan, isti začetek, ni preklicano.
        boolean taken = bookings.values().stream().anyMatch(b ->
                b.getTeacherId().equals(request.getTeacherId())
                && b.getDate().equals(request.getDate())
                && b.getStartTime().equals(request.getStartTime())
                && b.getStatus() != BookingStatus.CANCELLED);
        if (taken) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();   // 409
        }
        BookingResponse created = save(request.getTeacherId(), request.getUserId(),
                request.getDate(), request.getStartTime(),
                request.getDurationHours(), BookingStatus.PENDING);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);  // 201
    }

    // GET /bookings/{id}
    @Override
    public ResponseEntity<BookingResponse> getBookingById(Long id) {
        BookingResponse booking = bookings.get(id);
        if (booking == null) {
            return ResponseEntity.notFound().build();                    // 404
        }
        return ResponseEntity.ok(booking);                               // 200
    }

    // GET /bookings/user/{userId}?status=...   (status je neobvezen, lahko je null)
    @Override
    public ResponseEntity<List<BookingResponse>> getUserBookings(Long userId, BookingStatus status) {
        List<BookingResponse> result = bookings.values().stream()
                .filter(b -> b.getUserId().equals(userId))
                .filter(b -> status == null || b.getStatus() == status)
                .toList();
        return ResponseEntity.ok(result);
    }

    // GET /bookings/teacher/{teacherId}?date=...
    @Override
    public ResponseEntity<List<BookingResponse>> getTeacherBookings(Long teacherId, LocalDate date) {
        List<BookingResponse> result = bookings.values().stream()
                .filter(b -> b.getTeacherId().equals(teacherId))
                .filter(b -> b.getDate().equals(date))
                .toList();
        return ResponseEntity.ok(result);
    }

    // PATCH /bookings/{id}/status
    @Override
    public ResponseEntity<BookingResponse> updateBookingStatus(Long id, BookingStatusUpdate update) {
        BookingResponse booking = bookings.get(id);
        if (booking == null) {
            return ResponseEntity.notFound().build();                    // 404
        }
        booking.setStatus(update.getStatus());
        return ResponseEntity.ok(booking);
    }

    // Pomožna metoda: sestavi rezervacijo, ji da nov ID in jo shrani v mock "bazo".
    private BookingResponse save(Long teacherId, Long userId, LocalDate date,
                                 String startTime, Integer hours, BookingStatus status) {
        long id = idCounter.incrementAndGet();
        BookingResponse booking = new BookingResponse()
                .id(id)
                .teacherId(teacherId)
                .userId(userId)
                .date(date)
                .startTime(startTime)
                .durationHours(hours)
                .totalPrice(hours * 50.0)       // mock cena: 50 € na uro
                .status(status);
        bookings.put(id, booking);
        return booking;
    }
}