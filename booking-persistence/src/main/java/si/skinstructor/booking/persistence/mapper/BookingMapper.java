package si.skinstructor.booking.persistence.mapper;

import java.math.BigDecimal;

import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.persistence.entity.BookingEntity;

public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponse toResponse(BookingEntity entity) {
        return new BookingResponse()
                .id(entity.getId())
                .teacherId(entity.getTeacherId())
                .userId(entity.getUserId())
                .date(entity.getDate())
                .startTime(entity.getStartTime())
                .durationHours(entity.getDurationHours())
                .totalPrice(entity.getTotalPrice() == null ? null : entity.getTotalPrice().doubleValue())
                .status(entity.getStatus());
    }

    public static BookingEntity toEntity(BookingResponse response) {
        BookingEntity entity = new BookingEntity(
                response.getTeacherId(),
                response.getUserId(),
                response.getDate(),
                response.getStartTime(),
                response.getDurationHours(),
                response.getTotalPrice() == null ? null : BigDecimal.valueOf(response.getTotalPrice()),
                response.getStatus());
        entity.setId(response.getId());
        return entity;
    }
}