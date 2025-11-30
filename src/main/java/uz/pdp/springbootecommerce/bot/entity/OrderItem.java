package uz.pdp.springbootecommerce.bot.entity;

import lombok.*;
import uz.pdp.springbootecommerce.bot.baseAbs.BaseModel;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem extends BaseModel {
    private UUID productId;
    private int productCount;
}
