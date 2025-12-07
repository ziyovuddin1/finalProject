package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;

import java.io.Serializable;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ShoppingCartDto implements Serializable {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long cartId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long customerId;

    @NotNull(message = "Total is required")
    @PositiveOrZero(message = "Total cannot be negative")
    private double total;

    @NotNull(message = "Discount is required")
    @PositiveOrZero(message = "Discount cannot be negative")
    private double discount;

    @OneToMany(mappedBy = "shoppingCart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShoppingCartItemDto> shoppingCartItems;

}