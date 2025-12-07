package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.io.Serializable;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderDto implements Serializable {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long orderId;

    @NotNull(message = "Customer is required")
    private CustomerDto customer;

    @NotEmpty(message = "Order details should not be empty")
    @JsonIgnoreProperties({"orderId"})
    private List<OrderItemDto> orderItems;

    @NotNull(message = "Address is required")
    private AddressDto address;

    @NotNull(message = "Total is required")
    @PositiveOrZero(message = "Total cannot be negative")
    private double total;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(example = "ORDER_CREATED")
    private AppConstant.OrderStatus orderStatus;
}