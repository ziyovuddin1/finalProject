package uz.pdp.springbootecommerce.exceptions;

import io.jsonwebtoken.*;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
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

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ApiResponse> handleNpe(NullPointerException ex) {
        ApiResponse api = new ApiResponse("Null value error: " + ex.getMessage(), false);
        return new ResponseEntity<>(api, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ApiResponse> handleMissingPath(MissingPathVariableException ex) {
        ApiResponse api = new ApiResponse(
                "Path variable missing: " + ex.getVariableName(),
                false
        );
        return new ResponseEntity<>(api, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handleInvalidJson(HttpMessageNotReadableException ex) {
        ApiResponse api = new ApiResponse(
                "JSON parse error: " + ex.getMostSpecificCause().getMessage(),
                false
        );
        return new ResponseEntity<>(api, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        ApiResponse api = new ApiResponse(
                "Type mismatch error: " + ex.getMessage(),
                false
        );
        return new ResponseEntity<>(api, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse> handleValidation(ConstraintViolationException ex) {
        ApiResponse api = new ApiResponse(
                "Validation error: " + ex.getMessage(),
                false
        );
        return new ResponseEntity<>(api, HttpStatus.BAD_REQUEST);
    }




}
