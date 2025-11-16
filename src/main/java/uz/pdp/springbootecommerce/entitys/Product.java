package uz.pdp.springbootecommerce.entitys;

import jakarta.persistence.*;
import lombok.*;
import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Product extends BaseEntity {
    private String name;
    private Double price;

    @ManyToOne
    private Category category;

    @ManyToOne
    private Attachment attachment;
}
