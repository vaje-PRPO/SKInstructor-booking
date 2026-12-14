package si.skinstructor.booking.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.model.BookingStatus;

@Repository
public class MockBookingRepository implements BookingRepository {

    private final Map<Long, BookingResponse> bookings = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public MockBookingRepository() {
        save(createBooking(1L, 1L, LocalDate.of(2026, 12, 20),
                "10:00", 2, BookingStatus.CONFIRMED));

        save(createBooking(1L, 2L, LocalDate.of(2026, 12, 20),
                "14:00", 1, BookingStatus.PENDING));

        save(createBooking(2L, 1L, LocalDate.of(2026, 12, 21),
                "09:00", 3, BookingStatus.CANCELLED));
    }

    @Override
    public BookingResponse findById(Long id) {
        return bookings.get(id);
    }

    @Override
    public List<BookingResponse> findAll() {
        return new ArrayList<>(bookings.values());
    }

    @Override
    public BookingResponse save(BookingResponse booking) {
        if (booking.getId() == null) {
            booking.setId(idCounter.incrementAndGet());
        } else {
            idCounter.accumulateAndGet(booking.getId(), Math::max);
        }

        bookings.put(booking.getId(), booking);
        return booking;
    }

    @Override
    public void deleteById(Long id) {
        bookings.remove(id);
    }

    private BookingResponse createBooking(
            Long teacherId,
            Long userId,
            LocalDate date,
            String startTime,
            Integer hours,
            BookingStatus status) {

        return new BookingResponse()
                .teacherId(teacherId)
                .userId(userId)
                .date(date)
                .startTime(startTime)
                .durationHours(hours)
                .totalPrice(hours * 50.0)
                .status(status);
    }
}