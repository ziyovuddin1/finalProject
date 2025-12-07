package uz.pdp.springbootecommerce.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Validated
@Entity
public class ShoppingCart {

    @Id
    @Column(updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long cartId;

    @OneToOne(optional = false)
    @JoinColumn(nullable = false, unique = true)
    @JsonIgnore
    private Customer customer;

    @OneToMany(mappedBy = "shoppingCart", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ShoppingCartItem> shoppingCartItems = new ArrayList<>();

    @Column(nullable = false)
    @Min(value = 0, message = "Total must be greater than or equal to 0")
    private double total;

    @Column
    @Min(value = 0, message = "Discount must not be negative")
    private double discount;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    private void onPersistOrUpdate() {
        calculateTotalAndDiscount();
    }

    public void setShoppingCartItems(List<ShoppingCartItem> shoppingCartItems) {
        if (this.shoppingCartItems != null) {
            this.shoppingCartItems.forEach(item -> item.setShoppingCart(null));
        }
        this.shoppingCartItems = shoppingCartItems;
        if (shoppingCartItems != null) {
            this.shoppingCartItems.forEach(item -> item.setShoppingCart(this));
        }
        calculateTotalAndDiscount();
    }

    public void calculateTotalAndDiscount() {
        setTotal(0);
        setDiscount(0);
        if(!(shoppingCartItems == null || shoppingCartItems.isEmpty())) {
            shoppingCartItems.forEach(shoppingCartItem -> {
                double totalProductValue = shoppingCartItem.getProduct().getPrice() * shoppingCartItem.getQuantity();
                setTotal(getTotal() + totalProductValue);
                setDiscount(getDiscount() + totalProductValue * shoppingCartItem.getProduct().getDiscount() / 100);
            });
        }
    }

    @Override
    public String toString() {
        return "ShoppingCart{" +
                "cartId=" + cartId +
                ", customer=" + customer.getCustomerId() +
                ", shoppingCartItems=" + shoppingCartItems +
                ", total=" + total +
                ", discount=" + discount +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    public List<ShoppingCartItem> getProducts() {
        return  shoppingCartItems;
    }

    @PreRemove
    private void preRemove() {
        if (shoppingCartItems != null) {
            shoppingCartItems.clear();
        }
    }
}
