package si.skinstructor.booking.repository;

import java.util.List;
import java.time.LocalDate;

import si.skinstructor.booking.model.BookingResponse;

public interface BookingRepository {

    BookingResponse findById(Long id);

    List<BookingResponse> findAll();

    BookingResponse save(BookingResponse booking);

    void deleteById(Long id);
}