package uz.pdp.springbootecommerce.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.*;
import uz.pdp.springbootecommerce.entities.Address;

import java.io.Serializable;

@Value
@AllArgsConstructor
@NoArgsConstructor(force = true)
@Data
@Builder
public class AddressDto implements Serializable {
    @NotBlank(message = "Location cannot be blank")
    String location;

    @NotBlank(message = "City cannot be blank")
    String city;

    @NotBlank(message = "State cannot be blank")
    String state;

    @NotBlank(message = "Country cannot be blank")
    String country;

    public Address toEntity() {
        Address address = new Address();
        address.setLocation(this.location);
        address.setCity(this.city);
        address.setState(this.state);
        address.setCountry(this.country);
        return address;
    }

}