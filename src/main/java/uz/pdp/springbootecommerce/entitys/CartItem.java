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
 public class CartItem extends BaseEntity {
     @ManyToOne
     private Product product;

     private Integer quantity;
 }
