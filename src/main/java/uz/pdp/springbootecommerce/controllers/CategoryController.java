package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ApiResponse;
import uz.pdp.springbootecommerce.dtos.CategoryDto;
import uz.pdp.springbootecommerce.service.interfaces.CategoryService;


import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CATEGORIES;

@Validated
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EntityModel<CategoryDto>> createCategory(
            @Valid @RequestBody CategoryDto categoryDto) {
        CategoryDto createdCategory = this.categoryService.createCategory(categoryDto);
        Link selfLink = linkTo(methodOn(CategoryController.class).getCategory(createdCategory.getCategoryId())).withSelfRel();
        Link categoriesLink = linkTo(methodOn(CategoryController.class).getAllCategories()).withRel(CATEGORIES.getValue());
        return ResponseEntity
                .created(URI.create((selfLink).getHref()))
                .body(EntityModel.of(createdCategory,selfLink, categoriesLink));
    }

    @PutMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EntityModel<CategoryDto>> updateCategory(
            @Valid @RequestBody CategoryDto categoryDto,
            @PathVariable Long categoryId
    ) {
        CategoryDto updatedCategory = categoryService.updateCategory(categoryDto, categoryId);
        Link selfLink = linkTo(CategoryController.class).slash(updatedCategory.getCategoryId()).withSelfRel();
        return ResponseEntity.ok(EntityModel.of(updatedCategory, selfLink));
    }

    @DeleteMapping("/{categoryId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteCategory(
            @PathVariable Long categoryId
    ) {
        try {
            this.categoryService.deleteCategory(categoryId);
            return ResponseEntity.ok(
                    new ApiResponse(
                    "Category deleted successfully",
                    true
                    )
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{categoryId}")
    public ResponseEntity<EntityModel<CategoryDto>> getCategory(
            @PathVariable Long categoryId
    ) {
        CategoryDto category = this.categoryService.getCategoryById(categoryId);
        if (category == null) {
            return ResponseEntity.notFound().build();
        } else {
            Link selfLink = (Link) linkTo(CategoryController.class).slash(category.getCategoryId()).withSelfRel();
            Link allCategoriesLink = (Link) linkTo(CategoryController.class).slash("all").withRel(CATEGORIES.getValue());
            return ResponseEntity.ok(EntityModel.of(category, (org.springframework.hateoas.Link) selfLink, (org.springframework.hateoas.Link) allCategoriesLink));
        }
    }

    @GetMapping("/parent")
    public ResponseEntity<CollectionModel<CategoryDto>> getAllParentCategories(){
        List<CategoryDto> allParentCategories = this.categoryService.getAllParentCategories();
        return new ResponseEntity<>(
                CollectionModel.of(
                        allParentCategories,
                        linkTo(methodOn(CategoryController.class).getAllParentCategories()).withSelfRel()
                ),
                HttpStatus.OK
        );
    }

    @GetMapping("/parent/page")
    public ResponseEntity<Page<CategoryDto>> getAllParentCategoriesByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "categoryId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ){
        Page<CategoryDto> allParentCategoriesByPage = this.categoryService.getAllParentCategoriesByPage(page, size, sortBy, sortOrder);
        return new ResponseEntity<>(allParentCategoriesByPage,HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<CollectionModel<CategoryDto>> getAllCategories(){
        List<CategoryDto> allCategories = this.categoryService.getAllCategories();
        return new ResponseEntity<>(
                CollectionModel.of(
                        allCategories,
                        linkTo(methodOn(CategoryController.class).getAllCategories()).withSelfRel()
                ),
                HttpStatus.OK
        );
    }

    @GetMapping("/page")
    public ResponseEntity<Page<CategoryDto>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "categoryId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ){
        Page<CategoryDto> allCategoriesByPage = this.categoryService.getAllCategoriesByPage(page, size, sortBy, sortOrder);
        return new ResponseEntity<>(allCategoriesByPage,HttpStatus.OK);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTotalCategoriesCount() {
        return ResponseEntity.ok(this.categoryService.getTotalCategoriesCount());
    }

}