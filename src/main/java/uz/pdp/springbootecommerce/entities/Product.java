package uz.pdp.springbootecommerce.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @NotBlank(message = "Product name cannot be blank")
    @Column(nullable = false, length = 1000)
    private String name;

    @Lob
    @Column
    @Basic(fetch = FetchType.EAGER)
    private byte[] image;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    @NotNull(message = "Product price cannot be null")
    @Min(value = 0, message = "Product price must be greater than 0")
    private double price;

    @Column
    @Min(value = 0, message = "Discount must not be negative")
    private double discount;

    @Column
    @Min(value = 0, message = "Quantity in stock must be greater than 0")
    private int qtyInStock;

    @ManyToOne(optional = false)
    @JoinColumn(nullable = false)
    private Category category;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @Column
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private Long createdBy;
}