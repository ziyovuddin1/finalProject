package uz.pdp.springbootecommerce.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.validation.annotation.Validated;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Validated
@Entity(name = "orders")
public class Order {
    @Id
    @Column(updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Customer customer;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "order", fetch = FetchType.LAZY, orphanRemoval = true)
    private List<OrderItem> orderItems;

    @ManyToOne(optional = false, cascade = CascadeType.PERSIST)
    @JoinColumn
    private Address address;

    @Column(name = "total")
    @NotNull(message = "Total is required")
    @PositiveOrZero(message = "Total cannot be negative")
    private Double total;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private AppConstant.OrderStatus orderStatus;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    private void onPersistOrUpdate() {
        calculateTotal();
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        if (this.orderItems != null) {
            this.orderItems.forEach(orderItem -> orderItem.setOrder(null));
        }
        this.orderItems = orderItems;
        if (orderItems != null) {
            this.orderItems.forEach(orderItem -> orderItem.setOrder(this));
        }
        calculateTotal();
    }

    public void calculateTotal() {
        if (orderItems == null || orderItems.isEmpty()) {
            this.total = 0.0;          // 🔥 MUHIM: total bo‘sh bo‘lsa ham yozilish kerak
            return;
        }

        this.total = orderItems.stream()
                .mapToDouble(orderItem -> {
                    Double finalPrice = orderItem.getProduct().getPrice()
                            / 100 * (100 - orderItem.getProduct().getDiscount());
                    return finalPrice * orderItem.getQuantity();
                })
                .sum();
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", customer=" + customer +
                ", address=" + address +
                ", total=" + total +
                ", orderStatus=" + orderStatus +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}