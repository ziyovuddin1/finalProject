package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.io.Serial;
import java.io.Serializable;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Relation(itemRelation = "shoppingCartItem", collectionRelation = "shoppingCartItems")
public class ShoppingCartItemDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -2647249272100904224L;

    private long cartItemId;

    @NotNull(message = "Product is required")
    private ProductDto product;

    @NotNull(message = "Cart id is required")
    @Positive(message = "Cart id must be greater than 0")
    private long cartId;

    @NotNull(message = "Product quantity is required")
    @Positive(message = "Product quantity must be greater than 0")
    private long quantity;

}