package uz.pdp.springbootecommerce.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import uz.pdp.springbootecommerce.utils.AppConstant;


@Builder
@AllArgsConstructor
@Data
public class AuthenticationResponse {

    private String token;
    private String firstName;
    private String lastName;
    private long customerId;
    private String email;
    private AppConstant.Role role;
    private long cartId;

}
