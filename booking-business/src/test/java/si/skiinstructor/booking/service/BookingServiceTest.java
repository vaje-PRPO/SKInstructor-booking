package si.skinstructor.booking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import si.skinstructor.booking.model.BookingRequest;
import si.skinstructor.booking.model.BookingResponse;
import si.skinstructor.booking.model.BookingStatus;
import si.skinstructor.booking.model.BookingStatusUpdate;
import si.skinstructor.booking.repository.BookingRepository;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 20);

    @Mock
    private BookingRepository repository;

    @InjectMocks
    private BookingService service;

    // ---------- pomožne metode ----------

    private static BookingResponse booking(Long id, Long teacherId, Long userId,
                                           LocalDate date, String startTime,
                                           BookingStatus status) {
        return new BookingResponse()
                .id(id)
                .teacherId(teacherId)
                .userId(userId)
                .date(date)
                .startTime(startTime)
                .durationHours(1)
                .totalPrice(50.0)
                .status(status);
    }

    private static BookingRequest request(Long teacherId, Long userId,
                                          LocalDate date, String startTime,
                                          Integer durationHours) {
        return new BookingRequest()
                .teacherId(teacherId)
                .userId(userId)
                .date(date)
                .startTime(startTime)
                .durationHours(durationHours);
    }

    // ---------- getBookingById ----------

    @Test
    @DisplayName("getBookingById vrne rezervacijo, ki obstaja")
    void getBookingById_existing_returnsBooking() {
        BookingResponse existing = booking(1L, 1L, 1L, DAY, "10:00", BookingStatus.CONFIRMED);
        when(repository.findById(1L)).thenReturn(existing);

        BookingResponse result = service.getBookingById(1L);

        assertThat(result).isSameAs(existing);
    }

    @Test
    @DisplayName("getBookingById vrne null, če rezervacija ne obstaja")
    void getBookingById_missing_returnsNull() {
        when(repository.findById(99L)).thenReturn(null);

        assertThat(service.getBookingById(99L)).isNull();
    }

    // ---------- getUserBookings ----------

    @Test
    @DisplayName("getUserBookings brez statusa vrne vse rezervacije uporabnika")
    void getUserBookings_noStatus_returnsAllOfUser() {
        BookingResponse b1 = booking(1L, 1L, 1L, DAY, "10:00", BookingStatus.CONFIRMED);
        BookingResponse b2 = booking(2L, 1L, 1L, DAY, "12:00", BookingStatus.PENDING);
        BookingResponse other = booking(3L, 1L, 2L, DAY, "14:00", BookingStatus.PENDING);
        when(repository.findAll()).thenReturn(List.of(b1, b2, other));

        List<BookingResponse> result = service.getUserBookings(1L, null);

        assertThat(result).containsExactly(b1, b2);
    }

    @Test
    @DisplayName("getUserBookings s statusom filtrira tudi po statusu")
    void getUserBookings_withStatus_filtersByStatus() {
        BookingResponse confirmed = booking(1L, 1L, 1L, DAY, "10:00", BookingStatus.CONFIRMED);
        BookingResponse pending = booking(2L, 1L, 1L, DAY, "12:00", BookingStatus.PENDING);
        when(repository.findAll()).thenReturn(List.of(confirmed, pending));

        List<BookingResponse> result = service.getUserBookings(1L, BookingStatus.PENDING);

        assertThat(result).containsExactly(pending);
    }

    @Test
    @DisplayName("getUserBookings vrne prazen seznam za uporabnika brez rezervacij")
    void getUserBookings_unknownUser_returnsEmptyList() {
        when(repository.findAll()).thenReturn(
                List.of(booking(1L, 1L, 1L, DAY, "10:00", BookingStatus.CONFIRMED)));

        assertThat(service.getUserBookings(42L, null)).isEmpty();
    }

    // ---------- getTeacherBookings ----------

    @Test
    @DisplayName("getTeacherBookings vrne samo rezervacije učitelja na izbrani dan")
    void getTeacherBookings_filtersByTeacherAndDate() {
        BookingResponse match = booking(1L, 1L, 1L, DAY, "10:00", BookingStatus.CONFIRMED);
        BookingResponse otherDay = booking(2L, 1L, 1L, DAY.plusDays(1), "10:00", BookingStatus.CONFIRMED);
        BookingResponse otherTeacher = booking(3L, 2L, 1L, DAY, "10:00", BookingStatus.CONFIRMED);
        when(repository.findAll()).thenReturn(List.of(match, otherDay, otherTeacher));

        List<BookingResponse> result = service.getTeacherBookings(1L, DAY);

        assertThat(result).containsExactly(match);
    }

    @Test
    @DisplayName("getTeacherBookings vrne prazen seznam, če ni rezervacij")
    void getTeacherBookings_none_returnsEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.getTeacherBookings(1L, DAY)).isEmpty();
    }

    // ---------- createBooking ----------

    @Test
    @DisplayName("createBooking v prostem terminu shrani rezervacijo s statusom PENDING in ceno ur * 50")
    void createBooking_freeSlot_savesPendingBookingWithPrice() {
        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(any(BookingResponse.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse result = service.createBooking(request(1L, 5L, DAY, "10:00", 3));

        ArgumentCaptor<BookingResponse> captor = ArgumentCaptor.forClass(BookingResponse.class);
        verify(repository).save(captor.capture());
        BookingResponse saved = captor.getValue();

        assertThat(saved.getTeacherId()).isEqualTo(1L);
        assertThat(saved.getUserId()).isEqualTo(5L);
        assertThat(saved.getDate()).isEqualTo(DAY);
        assertThat(saved.getStartTime()).isEqualTo("10:00");
        assertThat(saved.getDurationHours()).isEqualTo(3);
        assertThat(saved.getTotalPrice()).isEqualTo(150.0);
        assertThat(saved.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(result).isSameAs(saved);
    }

    @Test
    @DisplayName("createBooking vrne null in ne shrani, če je termin potrjen")
    void createBooking_slotConfirmed_returnsNullAndDoesNotSave() {
        when(repository.findAll()).thenReturn(List.of(
                booking(1L, 1L, 2L, DAY, "10:00", BookingStatus.CONFIRMED)));

        BookingResponse result = service.createBooking(request(1L, 5L, DAY, "10:00", 1));

        assertThat(result).isNull();
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("createBooking vrne null, če je termin že rezerviran (PENDING)")
    void createBooking_slotPending_returnsNullAndDoesNotSave() {
        when(repository.findAll()).thenReturn(List.of(
                booking(1L, 1L, 2L, DAY, "10:00", BookingStatus.PENDING)));

        BookingResponse result = service.createBooking(request(1L, 5L, DAY, "10:00", 1));

        assertThat(result).isNull();
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("createBooking dovoli rezervacijo termina, ki je bil preklican")
    void createBooking_cancelledSlot_isStillAvailable() {
        when(repository.findAll()).thenReturn(List.of(
                booking(1L, 1L, 2L, DAY, "10:00", BookingStatus.CANCELLED)));
        when(repository.save(any(BookingResponse.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse result = service.createBooking(request(1L, 5L, DAY, "10:00", 1));

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(BookingStatus.PENDING);
    }

    @ParameterizedTest(name = "učitelj {0}, dan {1}, ura {2} ni v konfliktu")
    @CsvSource({
            "2, 2026-12-20, 10:00",   // drug učitelj
            "1, 2026-12-21, 10:00",   // drug dan
            "1, 2026-12-20, 11:00"    // drug začetek
    })
    @DisplayName("createBooking ne zazna konflikta, če se učitelj, dan ali ura razlikuje")
    void createBooking_differentTeacherDayOrTime_isAllowed(Long teacherId, LocalDate date, String startTime) {
        when(repository.findAll()).thenReturn(List.of(
                booking(1L, 1L, 2L, DAY, "10:00", BookingStatus.CONFIRMED)));
        when(repository.save(any(BookingResponse.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse result = service.createBooking(request(teacherId, 5L, date, startTime, 1));

        assertThat(result).isNotNull();
        verify(repository).save(any(BookingResponse.class));
    }

    // ---------- updateBookingStatus ----------

    @Test
    @DisplayName("updateBookingStatus spremeni status in shrani rezervacijo")
    void updateBookingStatus_existing_changesStatusAndSaves() {
        BookingResponse existing = booking(1L, 1L, 1L, DAY, "10:00", BookingStatus.PENDING);
        when(repository.findById(1L)).thenReturn(existing);
        when(repository.save(existing)).thenReturn(existing);

        BookingResponse result = service.updateBookingStatus(
                1L, new BookingStatusUpdate().status(BookingStatus.CONFIRMED));

        assertThat(result.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        verify(repository).save(existing);
    }

    @Test
    @DisplayName("updateBookingStatus vrne null in ne shrani, če rezervacija ne obstaja")
    void updateBookingStatus_missing_returnsNullAndDoesNotSave() {
        when(repository.findById(99L)).thenReturn(null);

        BookingResponse result = service.updateBookingStatus(
                99L, new BookingStatusUpdate().status(BookingStatus.CONFIRMED));

        assertThat(result).isNull();
        verify(repository, never()).save(any());
    }
}