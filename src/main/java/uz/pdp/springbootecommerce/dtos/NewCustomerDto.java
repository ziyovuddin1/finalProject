package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIncludeProperties;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Relation(itemRelation = "customer", collectionRelation = "customers")
public class NewCustomerDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -4970632778733952870L;

    private long customerId;

    @NotBlank(message = "First name is required")
    @Size(
            min = 3,
            max = 20,
            message = "First name must be between minimum of 3 characters and maximum of 20 characters"
    )
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(
            min = 3,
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

    @NotBlank(message = "Password cannot be blank")
    @Size(
            min = 3,
            max = 20,
            message = "Password must be between minimum of 3 characters " +
                    "and maximum of 20 characters"
    )
    private String password;

    private AppConstant.Role role;

    @NotNull(message = "Phone number is required")
    @Pattern(
            regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$",
            message = "Phone number must be a valid 10-digit number"
    )
    private String phoneNumber;

    @JsonIncludeProperties({"cartId"})
    private ShoppingCartDto shoppingCart;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    public AppConstant.Role getRole() {
        if (this.role != null) return this.role;
        if ("admin@gmail.com".equalsIgnoreCase(this.email)) return AppConstant.Role.ADMIN;
        return AppConstant.Role.USER;
    }
}