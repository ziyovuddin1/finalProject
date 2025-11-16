 package uz.pdp.springbootecommerce.entitys;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import uz.pdp.springbootecommerce.entitys.base.BaseEntity;
import uz.pdp.springbootecommerce.entitys.enums.OrderStatus;

import java.time.LocalDateTime;


 @Entity
 @Getter
 @Setter
 @ToString
 @AllArgsConstructor
 @NoArgsConstructor
 public class Order extends BaseEntity {
     @CreationTimestamp
     private LocalDateTime dateTime;

     @Enumerated(EnumType.STRING)
     private OrderStatus status;

     @ManyToOne
     private User user;
 }
