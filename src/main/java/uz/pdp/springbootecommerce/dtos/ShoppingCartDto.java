package uz.pdp.springbootecommerce.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ShoppingCartDto implements Serializable {
    private long cartId;

    @NotNull(message = "Customer id is required")
    @Positive(message = "Customer id must be greater than or equal to 1")
    private long customerId;

    @NotNull(message = "Total is required")
    @PositiveOrZero(message = "Total cannot be negative")
    private double total;

    @NotNull(message = "Discount is required")
    @PositiveOrZero(message = "Discount cannot be negative")
    private double discount;

    private List<ShoppingCartItemDto> shoppingCartItems;

}