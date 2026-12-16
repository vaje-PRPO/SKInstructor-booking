package si.skinstructor.booking.persistence.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.persistence.entity.BookingEntity;
import si.skinstructor.booking.persistence.mapper.BookingMapper;
import si.skinstructor.booking.repository.BookingRepository;

@Repository
public class JpaBookingRepository implements BookingRepository {

    private final BookingJpaRepository jpaRepository;

    public JpaBookingRepository(BookingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public BookingResponse findById(Long id) {
        return jpaRepository.findById(id)
                .map(BookingMapper::toResponse)
                .orElse(null);
    }

    @Override
    public List<BookingResponse> findAll() {
        return jpaRepository.findAll().stream()
                .map(BookingMapper::toResponse)
                .toList();
    }

    @Override
    public BookingResponse save(BookingResponse booking) {
        BookingEntity saved = jpaRepository.save(BookingMapper.toEntity(booking));
        return BookingMapper.toResponse(saved);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}