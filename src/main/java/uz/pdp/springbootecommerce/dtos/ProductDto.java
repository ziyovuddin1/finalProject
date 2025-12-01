package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public final class ProductDto implements Serializable {
    private long productId;

    @NotBlank(message = "Product name cannot be blank")
    @Size(
            max = 100,
            message = "Product name must be between minimum of 3 characters and maximum of 100 characters"
    )
    private String name;

    @NotNull(message = "Product image is required")
    @NotBlank(message = "Product image cannot be blank")
    private byte[] image;

    @NotBlank(message = "Product description cannot be blank")
    @Size(max = 1000, message = "Product description cannot be longer than 1000 characters")
    private String desc;

    @NotNull(message = "Product price is required")
    @Min(value = 0, message = "Product price cannot be negative")
    private double price;

    @NotNull(message = "Product discount is required")
    @Min(value = 0, message = "Product discount cannot be negative")
    private double discount;

    @NotNull(message = "Product quantity is required")
    @Min(value = 0, message = "Product quantity cannot be negative")
    private int qtyInStock;

    @NotNull(message = "Category ID is required")
    @Min(value = 1, message = "Category ID cannot be negative")
    private long categoryId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss:mm")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss:mm")
    private LocalDateTime updatedAt;

    private Long createdBy;
}