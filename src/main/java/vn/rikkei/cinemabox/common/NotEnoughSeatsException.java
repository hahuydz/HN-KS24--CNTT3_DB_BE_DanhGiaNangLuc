package vn.rikkei.cinemabox.common;

/**
 * Ném ra khi số ghế còn lại không đủ để đặt. GlobalExceptionHandler chuyển
 * thành 409 NOT_ENOUGH_SEATS.
 */
public class NotEnoughSeatsException extends RuntimeException {
    public NotEnoughSeatsException(String message) {
        super(message);
    }
}
