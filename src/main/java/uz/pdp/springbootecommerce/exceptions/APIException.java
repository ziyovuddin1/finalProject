package uz.pdp.springbootecommerce.exceptions;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Setter
@Getter
public class APIException extends RuntimeException {

    private final String message;
    private final HttpStatus httpStatus;

    public APIException(String message) {
        super(message);
        this.message = message;
        this.httpStatus= HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public APIException(String message, HttpStatus httpStatus) {
        super(message);
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public APIException(String message, Throwable cause) {
        super(message, cause);
        this.message = message;
        this.httpStatus= HttpStatus.INTERNAL_SERVER_ERROR;
    }

}