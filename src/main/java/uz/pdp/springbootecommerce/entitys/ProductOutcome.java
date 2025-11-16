 package uz.pdp.springbootecommerce.entitys;

 import    jakarta.persistence.Entity;
 import jakarta.persistence.ManyToOne;
 import lombok.*;
 import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

 import java.time.LocalDateTime;


 @Entity
 @Getter
 @Setter
 @ToString
 @AllArgsConstructor
 @NoArgsConstructor
 public class ProductOutcome extends BaseEntity {
     private Integer amount;
     private LocalDateTime dateTime;

     @ManyToOne
     private Product product;
 }
