package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ShoppingCartItemDto implements Serializable {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long cartItemId;

    @NotNull(message = "Product is required")
    @JsonIgnoreProperties({"name", "image", "description", "price", "discount", "qtyInStock", "categoryId", "createdBy"})
    private ProductDto product;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long cartId;

    @NotNull(message = "Product quantity is required")
    @Positive(message = "Product quantity must be greater than 0")
    private Long quantity;
}