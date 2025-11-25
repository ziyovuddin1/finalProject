package uz.pdp.springbootecommerce.service.interfaces;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import uz.pdp.springbootecommerce.dtos.AuthenticationRequest;
import uz.pdp.springbootecommerce.dtos.AuthenticationResponse;

public interface AuthenticationService {

    AuthenticationResponse authenticate(AuthenticationRequest authRequest, HttpServletRequest request);

    boolean authenticate(HttpServletRequest request);

    boolean isTokenValid(String token);

    void generatePasswordResetToken(String email) throws MessagingException;

    boolean resetPassword(String token, String newPassword);

    boolean isResetTokenValid(String token);

}