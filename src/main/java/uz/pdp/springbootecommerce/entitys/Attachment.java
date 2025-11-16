package uz.pdp.springbootecommerce.entitys;

import jakarta.persistence.Entity;
import lombok.*;
import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Attachment extends BaseEntity {
    private String imgUrl;
}
