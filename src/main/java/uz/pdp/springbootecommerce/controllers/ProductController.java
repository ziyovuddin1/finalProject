package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ApiResponse;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CATEGORY;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.PRODUCTS;

@Validated
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<EntityModel<ProductDto>> createProduct(
        @Valid @RequestBody ProductDto productDto
    ) {
        ProductDto createdProduct = this.productService.createProduct(productDto);
        EntityModel<ProductDto> productDtoEntityModel = EntityModel.of(
            createdProduct,
            linkTo(methodOn(ProductController.class).getProduct(createdProduct.getProductId())).withSelfRel(),
            linkTo(methodOn(CategoryController.class).getCategory(createdProduct.getCategoryId())).withRel(CATEGORY.getValue()),
            linkTo(methodOn(ProductController.class).getAllProducts()).withRel(PRODUCTS.getValue())
        );
        return new ResponseEntity<>(productDtoEntityModel, HttpStatus.CREATED);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN') or @productSecurity.isProductOwner(#productId)")
    public ResponseEntity<EntityModel<ProductDto>> updateProduct(
        @Valid @RequestBody ProductDto productDto,
        @PathVariable Long productId
    ) {
        ProductDto updatedProduct = this.productService.updateProduct(productDto, productId);
        EntityModel<ProductDto> productDtoEntityModel = EntityModel.of(
                updatedProduct,
                linkTo(methodOn(ProductController.class).getProduct(updatedProduct.getProductId())).withSelfRel(),
                linkTo(methodOn(CategoryController.class).getCategory(updatedProduct.getCategoryId())).withRel(CATEGORY.getValue()),
                linkTo(methodOn(ProductController.class).getAllProducts()).withRel(PRODUCTS.getValue())
        );
        return new ResponseEntity<>(productDtoEntityModel, HttpStatus.OK);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN') or @productSecurity.isProductOwner(#productId)")
    public ResponseEntity<ApiResponse> deleteProduct(
            @PathVariable Long productId
    ) {
        try {
            productService.deleteProduct(productId);
            return ResponseEntity.ok(new ApiResponse(
                            "Product deleted successfully",
                            true
                    ));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<EntityModel<ProductDto>> getProduct(
        @NotNull @Min(value = 0L, message = "Product id cannot be negative") @PathVariable Long productId
    ) {
        ProductDto productDto = this.productService.getProductById(productId);
        return ResponseEntity.ok(
                    EntityModel.of(
                            productDto,
                            linkTo(methodOn(ProductController.class).getProduct(productDto.getProductId())).withSelfRel(),
                            linkTo(methodOn(CategoryController.class).getCategory(productDto.getCategoryId())).withRel(CATEGORY.getValue())
                    )
            );
    }

    @GetMapping("/search")
    public ResponseEntity<CollectionModel<ProductDto>> getProductsByNameOrDesc(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size,
            @RequestParam String searchKey
    ) {
        List<ProductDto> productsByName = this.productService.getProductsByNameOrDesc(page, size, searchKey);
        return productsByName == null || productsByName.isEmpty() ?
                new ResponseEntity<>(HttpStatus.NO_CONTENT) :
                new ResponseEntity<>(
                        CollectionModel.of(
                                productsByName,
                                linkTo(methodOn(ProductController.class).getProductsByNameOrDesc(page, size, searchKey)).withSelfRel()
                        ),
                        HttpStatus.OK
                );
    }

    @GetMapping
    public ResponseEntity<CollectionModel<ProductDto>> getAllProducts(){
        List<ProductDto> allProducts = this.productService.getAllProducts();
        return new ResponseEntity<>(
                CollectionModel.of(
                        allProducts,
                        linkTo(methodOn(ProductController.class).getAllProducts()).withSelfRel()
                ),
                HttpStatus.OK
        );
    }

    @GetMapping("/page")
    public ResponseEntity<Page<ProductDto>> getAllProductsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ){
        Page<ProductDto> allProducts = this.productService.getAllProductsPerPage(page, size, sortBy, sortOrder);
        return new ResponseEntity<>(
                allProducts,
                HttpStatus.OK
        );
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<CollectionModel<ProductDto>> getAllProductsByCategory(
            @PathVariable long categoryId
    ){
        List<ProductDto> allProducts = this.productService.getAllProductsByCategory(categoryId);
        allProducts.forEach(productDto -> productDto.setQtyInStock(0));
        return new ResponseEntity<>(
                CollectionModel.of(
                        allProducts,
                        linkTo(methodOn(ProductController.class).getAllProductsByCategory(categoryId)).withSelfRel(),
                        linkTo(methodOn(CategoryController.class).getCategory(categoryId)).withRel(CATEGORY.getValue()),
                        linkTo(methodOn(ProductController.class).getAllProducts()).withRel(PRODUCTS.getValue())
                ),
                HttpStatus.OK
        );
    }
  
    @GetMapping("/category/{categoryId}/page")
    public ResponseEntity<Page<ProductDto>> getAllProductsByCategoryByPage(
            @PathVariable long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ){
        Page<ProductDto> allProducts = this.productService.getAllProductsByCategoryPerPage(
                categoryId, page, size, sortBy, sortOrder
        );
        return new ResponseEntity<>(
                allProducts,
                HttpStatus.OK
        );
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTotalProductsCount() {
        return ResponseEntity.ok(this.productService.getTotalProductsCount());
    }

}