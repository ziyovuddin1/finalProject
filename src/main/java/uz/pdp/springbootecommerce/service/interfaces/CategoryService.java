package uz.pdp.springbootecommerce.service.interfaces;

import org.springframework.data.domain.Page;
import uz.pdp.springbootecommerce.dtos.CategoryDto;
import uz.pdp.springbootecommerce.entities.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryService {

    CategoryDto createCategory(CategoryDto categoryDto);

    CategoryDto updateCategory(CategoryDto categoryDto , Long categoryId);

    List<CategoryDto> getAllParentCategories();

    Page<CategoryDto> getAllParentCategoriesByPage(int page, int size, String sortBy, String sortOrder);

    List<CategoryDto> getAllCategories();

    CategoryDto getCategoryById(Long categoryId);

    Page<CategoryDto> getAllCategoriesByPage(int page, int size, String sortBy, String sortOrder);

    void deleteCategory(Long categoryId);

    Long getTotalCategoriesCount();

    CategoryDto convertToDto(Category category);

    List<Category> getCategoryByParentId(Long id);

    List<CategoryDto> getCategoriesByParentId(Long parentCategoryId);
}