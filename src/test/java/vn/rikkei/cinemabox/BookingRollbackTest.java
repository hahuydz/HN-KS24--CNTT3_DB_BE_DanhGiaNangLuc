package vn.rikkei.cinemabox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookingRollbackTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void datVeHopLe_tra201VaTruGhe() throws Exception {
        int gheTruoc = showtimeRepository.findById(2L).orElseThrow().getAvailableSeats();
        long soVeTruoc = bookingRepository.count();

        // Khách 2 (STANDARD), suất 2 (giá 100.000), đặt 2 vé -> tổng 200.000 <= 1.000.000
        String body = """
                {
                  "customerId": 2,
                  "showtimeId": 2,
                  "quantity": 2
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.customerId").value(2))
                .andExpect(jsonPath("$.showtimeId").value(2))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.totalAmount").value(200000))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentRef").isNotEmpty())
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        int gheSau = showtimeRepository.findById(2L).orElseThrow().getAvailableSeats();
        assertThat(gheSau).isEqualTo(gheTruoc - 2);
        assertThat(bookingRepository.count()).isEqualTo(soVeTruoc + 1);
    }

    @Test
    void thanhToanBiTuChoi_tra402VaHoanTacDuLieu() throws Exception {
        int gheTruoc = showtimeRepository.findById(14L).orElseThrow().getAvailableSeats();
        long soVeTruoc = bookingRepository.count();

        // Khách 2 (STANDARD), suất 14 (giá 250.000), đặt 5 vé -> tổng 1.250.000 > 1.000.000
        String body = """
                {
                  "customerId": 2,
                  "showtimeId": 14,
                  "quantity": 5
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.status").value(402))
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"))
                .andExpect(jsonPath("$.path").value("/api/bookings"));

        int gheSau = showtimeRepository.findById(14L).orElseThrow().getAvailableSeats();
        assertThat(gheSau).isEqualTo(gheTruoc);
        assertThat(bookingRepository.count()).isEqualTo(soVeTruoc);
    }
}
