package uz.pdp.springbootecommerce.bot.entity;

import lombok.*;
import uz.pdp.springbootecommerce.bot.baseAbs.BaseModel;

import java.util.List;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order extends BaseModel {
    private UUID userId;
    private String orderNumber;
    private List<OrderItem> ordersByUser;
    private double totalPrice;
    private OrderStatus status;
}
