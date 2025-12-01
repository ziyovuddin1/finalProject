package uz.pdp.springbootecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.CategoryDto;
import uz.pdp.springbootecommerce.entities.Category;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CategoryRepo;
import uz.pdp.springbootecommerce.service.interfaces.CategoryService;

import java.util.List;
import java.util.Optional;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CATEGORY;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepo categoryRepo;
    private final ModelMapper modelMapper;

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        Category category = dtoToCategory(categoryDto);
        if(category.getParentCategory() !=  null) {
            Category parentCategory = categoryRepo.findById(category.getParentCategory().getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            CATEGORY.getValue(), "id", category.getParentCategory().getCategoryId())
                    );
            category.setParentCategory(parentCategory);
        }
        Category addedCategory = this.categoryRepo.save(category);
        return categoryToDto(addedCategory);
    }

    @Override
    public CategoryDto updateCategory(CategoryDto categoryDto, Long categoryId) {
        Category category = dtoToCategory(categoryDto);
        Category categoryInDB = this.categoryRepo.findById(categoryId).
                orElseThrow(() -> new ResourceNotFoundException(
                        CATEGORY.getValue(), "id" , categoryId));
        categoryInDB.setCategoryId(category.getCategoryId());
        categoryInDB.setName(category.getName());
        categoryInDB.setImage(category.getImage());
        categoryInDB.setDescription(category.getDescription());
        if(category.getParentCategory() !=  null) {
            Category parentCategory = categoryRepo.findById(category.getParentCategory().getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            CATEGORY.getValue(), "id", category.getParentCategory().getCategoryId())
                    );
            categoryInDB.setParentCategory(parentCategory);
        } else {
            categoryInDB.setParentCategory(null);
        }
        categoryInDB.setActive(category.isActive());

        this.categoryRepo.save(categoryInDB);

        return categoryToDto(categoryInDB);
    }

    @Override
    public void deleteCategory(Long categoryId) {
        this.categoryRepo.deleteById(categoryId);
    }


    @Override
    @Transactional(readOnly = true)
    public Long getTotalCategoriesCount() {
        return this.categoryRepo.count();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDto getCategoryById(Long categoryId) throws ResourceNotFoundException {
        return categoryToDto(
                this.categoryRepo.findById(categoryId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Category", "id", categoryId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return this.categoryRepo.findAll().stream()
                .map(this::categoryToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllParentCategories() {
        return this.categoryRepo.findAllByParentCategoryIsNull().stream()
                .map(this::categoryToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDto>getAllParentCategoriesByPage(int page, int size, String sortBy, String sortOrder) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy));
        return this.categoryRepo.findAllByParentCategoryIsNull(pageRequest)
                .map(this::categoryToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryDto> getAllCategoriesByPage(int page, int size, String sortBy, String sortOrder) {
        return this.categoryRepo.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy)))
                .map(this::categoryToDto);
    }

    @Override
    public CategoryDto convertToDto(Category category) {
        return categoryToDto(category);
    }

    @Override
    public Category convertToEntity(CategoryDto categoryDto) {
        return dtoToCategory(categoryDto);
    }

    @Override
    public Optional<Category> findByName(String name) {
        return Optional.ofNullable(categoryRepo.findByName(name)
                .orElseThrow(() -> new RuntimeException("Category not found: " + name)));
    }

    private Category dtoToCategory(CategoryDto categoryDto){
        Category category = this.modelMapper.map(categoryDto, Category.class);
        category.setParentCategory(categoryDto.getParentCategory());
        return category;
    }
    private CategoryDto categoryToDto(Category category) {
        return this.modelMapper.map(category, CategoryDto.class);
    }
}