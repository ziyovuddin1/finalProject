package uz.pdp.springbootecommerce.service.impl;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import org.thymeleaf.context.Context;
import uz.pdp.springbootecommerce.dtos.AuthenticationRequest;
import uz.pdp.springbootecommerce.dtos.AuthenticationResponse;
import uz.pdp.springbootecommerce.dtos.CustomerDto;
import uz.pdp.springbootecommerce.entities.PasswordResetToken;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.PasswordResetTokenRepo;
import uz.pdp.springbootecommerce.repo.UserRepo;
import uz.pdp.springbootecommerce.security.JwtService;
import uz.pdp.springbootecommerce.service.interfaces.AuthenticationService;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.service.interfaces.EmailService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationServiceImpl implements AuthenticationService {

    @Value("${frontendDomainUrl:http://localhost:5173}")
    private String frontendDomainUrl;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomerService customerService;
    private final PasswordResetTokenRepo passwordResetTokenRepo;
    private final UserRepo userRepo;
    private final EmailService emailService;

    public AuthenticationResponse authenticate(AuthenticationRequest authRequest, HttpServletRequest request) {
        if (authRequest == null || authRequest.getEmail() == null || authRequest.getPassword() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email va password bo‘sh bo‘lishi mumkin emas");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            authRequest.getEmail(),
                            authRequest.getPassword()
                    )
            );
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email yoki parol noto‘g‘ri");
        }

        User savedUser = this.userService.getUserByEmail(authRequest.getEmail());

        CustomerDto customerDto;
        try {
            customerDto = this.customerService.getCustomerByEmail(authRequest.getEmail());
        } catch (ResourceNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer topilmadi");
        }

        Long cartId = customerDto.getShoppingCart() != null ? customerDto.getShoppingCart().getCartId() : null;

        String jwtToken = this.jwtService.generateToken(savedUser);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .firstName(customerDto.getFirstName())
                .lastName(customerDto.getLastName())
                .customerId(customerDto.getCustomerId())
                .email(customerDto.getEmail())
                .role(customerDto.getRole())
                .cartId(cartId)
                .build();
    }

    @Override
    public boolean authenticate(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        return
                authorization != null &&
                authorization.startsWith("Bearer ") &&
                isTokenValid(authorization.substring(7));
    }

    @Override
    public boolean isTokenValid(String token) {
        String username = jwtService.extractUsername(token);
        User user = userService.getUserByEmail(username);
        return jwtService.isTokenValid(token,user);
    }

    public void generatePasswordResetToken(String email) throws MessagingException {
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .email(email)
                .expiryDate(LocalDateTime.now().plusHours(1)) // <-- expiryDate qo‘shildi
                .build();

        passwordResetTokenRepo.save(resetToken);

        String resetUrl = frontendDomainUrl + "/reset-password?token=" + token;
        sendPasswordResetEmail(email, resetUrl);
    }


    @Transactional
    public boolean resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = passwordResetTokenRepo.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("PasswordResetToken", "token", token));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            return false;
        }

        User user = userRepo.findByEmailIgnoreCase(resetToken.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", resetToken.getEmail()));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        passwordResetTokenRepo.delete(resetToken);

        return true;
    }



    @Override
    @Transactional
    public boolean isResetTokenValid(String token) {
        return passwordResetTokenRepo.findByToken(token)
                .orElseThrow( () -> new ResourceNotFoundException("PasswordRestToken", "token", token))
                .getExpiryDate().isAfter(LocalDateTime.now());
    }

    public void sendPasswordResetEmail(String email, String resetUrl) throws MessagingException {
        try {
            Context context = new Context();
            context.setVariable("resetUrl", resetUrl);
            emailService.sendMimeMessage(email, "Password Reset Request", context, "resetPassword");
        } catch (MessagingException e) {
            throw new MessagingException("Failed to send password reset email", e);
        }
    }

}