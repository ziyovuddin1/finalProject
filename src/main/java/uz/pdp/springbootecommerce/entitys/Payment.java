 package uz.pdp.springbootecommerce.entitys;

 import jakarta.persistence.Entity;
 import jakarta.persistence.ManyToOne;
 import lombok.*;
 import org.hibernate.annotations.CreationTimestamp;
 import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

 import java.time.LocalDateTime;


 @Entity
 @Getter
 @Setter
 @ToString
 @AllArgsConstructor
 @NoArgsConstructor
 public class Payment extends BaseEntity {
     private Integer amount;

     @CreationTimestamp
     private LocalDateTime dateTime;

     @ManyToOne
     private Order order;
 }
