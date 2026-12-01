package vn.rikkei.cinemabox.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void getBookingById_traVeChiTietDonDatVe() throws Exception {
        mvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Nguyễn Văn An"))
                .andExpect(jsonPath("$.movieTitle").value("Biệt Đội Sấm Sét"))
                .andExpect(jsonPath("$.startTime").value("2026-12-04T19:00:00"))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.totalAmount").value(216000))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void getBookingById_khongTimThayTra404() throws Exception {
        mvc.perform(get("/api/bookings/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/bookings/9999"));
    }

    @Test
    void kiemTra3CauSqlInternChayDungTrenH2() throws Exception {
        String sql1 = Files.readString(Path.of("sql/intern/i1_phim_dai.sql"));
        List<Map<String, Object>> r1 = jdbcTemplate.queryForList(sql1);
        assertThat(r1).hasSize(3);
        assertThat(r1.get(0).keySet()).containsExactly("TITLE", "GENRE", "DURATION_MIN");
        assertThat(r1.get(0).get("TITLE")).isEqualTo("Lời Hứa Năm Ấy");

        String sql2 = Files.readString(Path.of("sql/intern/i2_suat_theo_gia.sql"));
        List<Map<String, Object>> r2 = jdbcTemplate.queryForList(sql2);
        assertThat(r2).hasSize(3);
        assertThat(r2.get(0).keySet()).containsExactly("TITLE", "ROOM_NAME", "START_TIME", "PRICE");
        assertThat(r2.get(0).get("PRICE")).isEqualTo(110000L);

        String sql3 = Files.readString(Path.of("sql/intern/i3_ve_da_huy.sql"));
        List<Map<String, Object>> r3 = jdbcTemplate.queryForList(sql3);
        assertThat(r3).hasSize(2);
        assertThat(r3.get(0).keySet()).containsExactly("BOOKING_ID", "FULL_NAME", "EMAIL", "TITLE", "CREATED_AT");
        assertThat(r3.get(0).get("BOOKING_ID")).isEqualTo(8L);
    }
}
