 package uz.pdp.springbootecommerce.entitys;

 import jakarta.persistence.*;
 import lombok.*;
 import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

 import java.util.ArrayList;
 import java.util.List;


 @Entity
 @Getter
 @Setter
 @AllArgsConstructor
 @NoArgsConstructor
 public class Cart extends BaseEntity {
     @OneToOne
     private User user;

     @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
     private List<CartItem> items = new ArrayList<>();
 }
