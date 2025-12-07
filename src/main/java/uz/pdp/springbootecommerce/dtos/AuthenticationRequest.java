package uz.pdp.springbootecommerce.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationRequest {
    @NotBlank(message = "Email cannot be blank")
    @Schema(example = "admin@gmail.com")
    @Email
    private String email;

    @NotBlank(message = "Password cannot be blank")
    @Schema(example = "Admin@123")
    private String password;
}
