package uz.pdp.springbootecommerce.entitys;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.*;
import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem extends BaseEntity {
    @ManyToOne
    private Order order;

    @ManyToOne
    private Product product;

    private Integer amount;
}
