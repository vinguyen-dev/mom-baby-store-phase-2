package iuh.student.www.shared.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AppException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;

    public AppException(HttpStatus status, String errorCode, String message) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public static AppException notFound(String msg)    { return new AppException(HttpStatus.NOT_FOUND, "NOT_FOUND", msg); }
    public static AppException badRequest(String msg)  { return new AppException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", msg); }
    public static AppException unauthorized(String msg){ return new AppException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", msg); }
    public static AppException conflict(String msg)    { return new AppException(HttpStatus.CONFLICT, "CONFLICT", msg); }
    public static AppException forbidden(String msg)   { return new AppException(HttpStatus.FORBIDDEN, "FORBIDDEN", msg); }
}