package uz.pdp.springbootecommerce.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.io.Serializable;

@Value
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class AddressDto implements Serializable {
    Long addressId;

    @NotBlank(message = "Location cannot be blank")
    String location;

    @NotBlank(message = "City cannot be blank")
    String city;

    @NotBlank(message = "State cannot be blank")
    String state;

    @NotBlank(message = "Country cannot be blank")
    String country;
}