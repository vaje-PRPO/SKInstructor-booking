package si.skinstructor.booking.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import si.skinstructor.booking.api.BookingApi;
import si.skinstructor.booking.model.BookingRequest;
import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.model.BookingStatus;
import si.skinstructor.booking.model.BookingStatusUpdate;
import si.skinstructor.booking.service.BookingService;

@RestController
public class BookingController implements BookingApi {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // POST /bookings
    @Override
    public ResponseEntity<BookingResponse> createBooking(BookingRequest request) {

        BookingResponse created = bookingService.createBooking(request);

        if (created == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /bookings/{id}
    @Override
    public ResponseEntity<BookingResponse> getBookingById(Long id) {

        BookingResponse booking = bookingService.getBookingById(id);

        if (booking == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(booking);
    }

    // GET /bookings/user/{userId}
    @Override
    public ResponseEntity<List<BookingResponse>> getUserBookings(
            Long userId, BookingStatus status) {

        List<BookingResponse> result =
                bookingService.getUserBookings(userId, status);

        return ResponseEntity.ok(result);
    }

    // GET /bookings/teacher/{teacherId}
    @Override
    public ResponseEntity<List<BookingResponse>> getTeacherBookings(
            Long teacherId, LocalDate date) {

        List<BookingResponse> result =
                bookingService.getTeacherBookings(teacherId, date);

        return ResponseEntity.ok(result);
    }

    // PATCH /bookings/{id}/status
    @Override
    public ResponseEntity<BookingResponse> updateBookingStatus(
            Long id, BookingStatusUpdate update) {

        BookingResponse booking =
                bookingService.updateBookingStatus(id, update);

        if (booking == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(booking);
    }
}