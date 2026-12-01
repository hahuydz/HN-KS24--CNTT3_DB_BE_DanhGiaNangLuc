# Bài làm CinemaBox – Database + Backend

Họ tên: hà quang huy
Mã sinh viên: b24dtcn112
Lớp:cntt3

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [x] I2  - [x] I3  - [x] Endpoint GET /api/bookings/{id}
- [ ] F1  - [ ] F2  - [ ] F3  - [ ] API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có): Đã hoàn thành toàn bộ Mục 4.1 (3 câu SQL trong `sql/intern/` và endpoint `GET /api/bookings/{id}` theo cấu trúc `Controller -> Service -> Repository -> DTO` với `BookingDetailResponse` 7 trường, `@Transactional(readOnly = true)` để tránh `LazyInitializationException`, và ném `ResourceNotFoundException` khi không tìm thấy để trả về `404 NOT_FOUND`).

## Pha 2 (được dùng AI)         

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Em dùng khóa bi quan ở mức bản ghi (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) trên phương thức `ShowtimeRepository.findByIdForUpdate(Long id)` (`SELECT s FROM Showtime s WHERE s.id = :id`). Cách này chỉ khóa đúng dòng `showtime` đang được đặt trong thời gian transaction chạy thay vì `synchronized` toàn bộ service, nên các suất chiếu khác nhau vẫn đặt song song bình thường mà không bị đọc trùng số ghế trống hoặc trừ âm ghế. Giải pháp được kiểm chứng qua chạy thực tế transaction đặt vé trong `BookingRollbackTest` (`datVeHopLe_tra201VaTruGhe`).

### Cách bạn hoàn tác khi thanh toán lỗi

Phương thức `BookingService.create(CreateBookingRequest)` được đánh dấu `@Transactional`. Trong transaction, hệ thống tìm `Customer` và `Showtime` (có khóa ghi), kiểm tra `available_seats >= quantity` (thiếu thì ném `NotEnoughSeatsException` -> `409 NOT_ENOUGH_SEATS`), tính `totalAmount` (khách `GOLD` giảm 15%: `(totalAmount * 85) / 100`), trừ `available_seats` rồi gọi `paymentGateway.charge(...)`. Khi số tiền vượt hạn mức 1.000.000 đồng, `FakePaymentGateway` ném `PaymentFailedException` (là `RuntimeException`), `GlobalExceptionHandler` bắt và trả về `402 PAYMENT_FAILED`, đồng thời Spring `@Transactional` tự động rollback toàn bộ thao tác DB (không trừ ghế và không lưu vé).

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

- `vn.rikkei.cinemabox.booking.BookingControllerTest`:
  - `getBookingById_traVeChiTietDonDatVe`: gọi `GET /api/bookings/1`, kiểm tra trả `200 OK` và đủ 7 trường của `BookingDetailResponse`.
  - `getBookingById_khongTimThayTra404`: gọi `GET /api/bookings/9999`, kiểm tra trả `404 NOT_FOUND` đúng cấu trúc `ApiError`.
  - `kiemTra3CauSqlInternChayDungTrenH2`: chạy trực tiếp 3 file SQL `i1_phim_dai.sql`, `i2_suat_theo_gia.sql`, `i3_ve_da_huy.sql` trên H2 và kiểm tra tên cột, số dòng, thứ tự sắp xếp.
- `vn.rikkei.cinemabox.BookingRollbackTest`:
  - `datVeHopLe_tra201VaTruGhe`: gọi `POST /api/bookings` hợp lệ (tổng tiền `200.000`), kiểm tra trả `201 Created`, `status = CONFIRMED`, `paymentRef` khác rỗng, `available_seats` giảm đúng `quantity` và số lượng vé tăng 1.
  - `thanhToanBiTuChoi_tra402VaHoanTacDuLieu`: gọi `POST /api/bookings` với tổng tiền `1.250.000 > 1.000.000`, kiểm tra trả `402 PAYMENT_FAILED` và dữ liệu được hoàn tác nguyên trạng (`available_seats` và tổng số `Booking` không đổi).

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Hỗ trợ làm Mục 4.1 (3 câu SQL tầng Intern và endpoint `GET /api/bookings/{id}`) | Viết 3 câu SELECT trong `sql/intern/` và tổ chức `BookingController`, `BookingService`, `BookingDetailResponse` giống gói `movie` | Giữ nguyên vì code đơn giản, đúng tên cột/trường đề yêu cầu, có `@Transactional(readOnly = true)` tránh `LazyInitializationException` |
| 2 | Hỗ trợ làm Mục 4.3 (`POST /api/bookings`, chống bán vượt ghế, hoàn tác khi thanh toán lỗi) | Dùng `CreateBookingRequest` (Bean Validation), `BookingResponse`, `@Lock(LockModeType.PESSIMISTIC_WRITE)` trên `ShowtimeRepository`, xử lý lỗi 400/402/409 ở `GlobalExceptionHandler` | Giữ phần bắt buộc (4.3.1, 4.3.2, 4.3.3), bỏ qua mục nâng cao 4.3.4 để tập trung đúng yêu cầu |
| 3 | Viết test kiểm tra đặt vé, rollback và kiểm tra lỗi biên dịch | Tạo `BookingControllerTest`, `BookingRollbackTest`, sửa thiếu dấu `}` ở cuối `ApiError.java` và chạy test với Gradle | Giữ toàn bộ test vì chạy xanh tất cả case (`TuKiemTraTest`, `BookingControllerTest`, `BookingRollbackTest`) |
