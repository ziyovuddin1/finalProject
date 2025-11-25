package uz.pdp.springbootecommerce.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.server.core.Relation;

import java.io.Serial;
import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Relation(itemRelation = "orderItem", collectionRelation = "orderItems")
public class OrderItemDto implements Serializable {

    @Serial
    private static final long serialVersionUID = -5054394287337400890L;

    private long orderItemId;

    private long orderId;

    @NotNull(message = "Product is required")
    private ProductDto product;

    @NotNull(message = "Product quantity is required")
    @Positive(message = "Product quantity must be greater than 0")
    private long quantity;

}