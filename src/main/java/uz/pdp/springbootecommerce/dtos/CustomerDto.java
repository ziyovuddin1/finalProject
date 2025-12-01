package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.*;
import lombok.*;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.io.Serializable;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@Data
@RequiredArgsConstructor
public class CustomerDto implements Serializable {
    private long customerId;

    @NotBlank(message = "First name is required")
    @Size(
            max = 20,
            message = "First name must be between minimum of 3 characters and maximum of 20 characters"
    )
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(
            max = 20,
            message = "Last name must be between minimum of 3 characters " +
                    "and maximum of 20 characters"
    )
    private String lastName;

    @NotBlank(message = "Email address is required")
    @Email(message = "Email address is not valid",
            regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    )
    private String email;

    private String password;

    @NotNull(message = "Phone number is required")
    @Pattern(
            regexp = "^(\\+?\\d{0,3}?[- ]?)\\d{10}$",
            message = "Phone number must be a valid 10-digit number"
    )
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private AppConstant.Role role;

    @JsonIncludeProperties({"cartId"})
    private ShoppingCartDto shoppingCart;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}