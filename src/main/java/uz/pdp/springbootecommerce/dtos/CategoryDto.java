package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.springbootecommerce.entities.Category;

import java.io.Serializable;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CategoryDto implements Serializable {
    private Long categoryId;
    
    @NotBlank(message = "Category name cannot be blank")
    @Size(min = 3, max = 50, message = "Category name must be between 3 and 50 characters")
    private String name;

    private byte[] image;
    
    @NotBlank(message = "Category cannot be blank")
    private String desc;

    private Category parentCategory;
    
    @NotNull(message = "Category should be either active or non-active")
    private Boolean active;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss:mm")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss:mm")
    private LocalDateTime updatedAt;

}