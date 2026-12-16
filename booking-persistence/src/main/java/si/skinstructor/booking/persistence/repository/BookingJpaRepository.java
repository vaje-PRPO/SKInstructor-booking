package si.skinstructor.booking.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import si.skinstructor.booking.persistence.entity.BookingEntity;

public interface BookingJpaRepository extends JpaRepository<BookingEntity, Long> {
}