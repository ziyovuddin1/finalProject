package uz.pdp.springbootecommerce.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uz.pdp.springbootecommerce.entities.Category;

import java.io.Serializable;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CategoryDto implements Serializable {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long categoryId;

    @NotBlank(message = "Category name cannot be blank")
    @Size(min = 3, max = 50, message = "Category name must be between 3 and 50 characters")
    private String name;

    @Schema(example = "[12, 12]")
    private byte[] image;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean active;

    @NotBlank(message = "Category cannot be blank")
    private String description;

    @JsonIgnoreProperties({"name", "description", "image", "parentCategory", "active", "createdAt", "updatedAt"})
    private Category parentCategory;
}