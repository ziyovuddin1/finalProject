package uz.pdp.springbootecommerce.bot.entity;

import lombok.*;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public final class CartItem {
    private UUID productId;
    private int quantity;
}
