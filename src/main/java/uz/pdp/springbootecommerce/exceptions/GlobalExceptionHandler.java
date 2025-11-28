package uz.pdp.springbootecommerce.exceptions;

import io.jsonwebtoken.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import uz.pdp.springbootecommerce.dtos.ApiResponse;
import org.springframework.security.access.AccessDeniedException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse> resourceNotFoundExceptionHandler(
            ResourceNotFoundException ex
    ){
        ApiResponse apiResponse = new ApiResponse(ex.getMessage(), false);

        return new ResponseEntity<>(
                apiResponse,
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> methodArgumentNotValidExceptionHandler(
            MethodArgumentNotValidException ex
    ){

        HashMap<String, String> errorList = new HashMap<>();

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errorList.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return new ResponseEntity<>(errorList, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(APIException.class)
    public ResponseEntity<ApiResponse> apiExceptionHandler(APIException ex) {

        HttpStatus status = ex.getHttpStatus() != null
                ? ex.getHttpStatus()
                : HttpStatus.BAD_REQUEST;

        ApiResponse apiResponse = new ApiResponse(ex.getMessage(), false);

        return new ResponseEntity<>(
                apiResponse,
                status
        );
    }

    @ExceptionHandler({
            BadCredentialsException.class,
            IllegalArgumentException.class
    })
    public ResponseEntity<ApiResponse> badCredentialsOrIllegalArgumentExceptionHandler(RuntimeException ex) {
        ApiResponse apiResponse = new ApiResponse(ex.getMessage(), false);

        return new ResponseEntity<>(
                apiResponse,
                HttpStatus.BAD_REQUEST
        );

    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse> handleAccessDeniedException(AccessDeniedException ex) {
        ApiResponse apiResponse = new ApiResponse(
                "Ishladi, sizda bunday huquqlar yoq",
                false
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler({
            JwtException.class,
            UsernameNotFoundException.class
    })
    public ResponseEntity<ApiResponse> authenticationExceptionHandler(Exception ex) {
        HttpStatus status = HttpStatus.UNAUTHORIZED;

        if (ex instanceof MalformedJwtException ||
                ex instanceof UnsupportedJwtException ||
                ex instanceof PrematureJwtException) {
            status = HttpStatus.BAD_REQUEST;
        }

        ApiResponse apiResponse = new ApiResponse(ex.getMessage(), false);

        return new ResponseEntity<>(
                apiResponse,
                status
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> globalExceptionHandler(Exception ex) {
        ApiResponse apiResponse = new ApiResponse(
                "Internal server error",
                false
        );

        return new ResponseEntity<>(
                apiResponse,
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
