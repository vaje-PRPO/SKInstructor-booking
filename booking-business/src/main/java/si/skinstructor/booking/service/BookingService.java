package si.skinstructor.booking.service;

import java.util.List;

import org.springframework.stereotype.Service;

import si.skinstructor.booking.model.BookingRequest;
import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.model.BookingStatus;
import si.skinstructor.booking.repository.BookingRepository;

import si.skinstructor.booking.model.BookingStatusUpdate;
import java.time.LocalDate;

@Service
public class BookingService {

    private final BookingRepository repository;

    public BookingService(BookingRepository repository) {
        this.repository = repository;
    }

    // Poišče rezervacijo po ID-ju
    public BookingResponse getBookingById(Long id) {
        return repository.findById(id);
    }

    // Vrne vse rezervacije določenega uporabnika
    public List<BookingResponse> getUserBookings(Long userId, BookingStatus status) {
        return repository.findAll().stream()
                .filter(b -> b.getUserId().equals(userId))
                .filter(b -> status == null || b.getStatus() == status)
                .toList();
    }

    // Vrne rezervacije učitelja na določen dan
    public List<BookingResponse> getTeacherBookings(Long teacherId,
                                                      java.time.LocalDate date) {
        return repository.findAll().stream()
                .filter(b -> b.getTeacherId().equals(teacherId))
                .filter(b -> b.getDate().equals(date))
                .toList();
    }

    // Ustvari novo rezervacijo

    public BookingResponse createBooking(BookingRequest request) {

        // Preverimo, ali je učitelj v tem terminu že zaseden
        boolean taken = repository.findAll().stream().anyMatch(b ->
                b.getTeacherId().equals(request.getTeacherId())
                && b.getDate().equals(request.getDate())
                && b.getStartTime().equals(request.getStartTime())
                && b.getStatus() != BookingStatus.CANCELLED);

        if (taken) {
            return null;
        }

        // Ustvarimo novo rezervacijo
        BookingResponse booking = new BookingResponse()
                .teacherId(request.getTeacherId())
                .userId(request.getUserId())
                .date(request.getDate())
                .startTime(request.getStartTime())
                .durationHours(request.getDurationHours())
                .totalPrice(request.getDurationHours() * 50.0)
                .status(BookingStatus.PENDING);

        return repository.save(booking);
    }

    // Spremeni status rezervacije
    public BookingResponse updateBookingStatus(
            Long id, BookingStatusUpdate update) {

        BookingResponse booking = repository.findById(id);

        if (booking == null) {
            return null;
        }

        booking.setStatus(update.getStatus());

        return repository.save(booking);
    }
}