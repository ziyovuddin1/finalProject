package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ApiResponse;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ProductDto> createProduct(
            @Valid @RequestBody ProductDto productDto
    ) {
        ProductDto createdProduct = this.productService.createProduct(productDto);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN') or @productSecurity.isProductOwner(#productId)")
    public ResponseEntity<ProductDto> updateProduct(
            @Valid @RequestBody ProductDto productDto,
            @PathVariable Long productId
    ) {
        ProductDto updatedProduct = this.productService.updateProduct(productDto, productId);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasRole('ADMIN') or @productSecurity.isProductOwner(#productId)")
    public ResponseEntity<ApiResponse> deleteProduct(@PathVariable Long productId) {
        try {
            productService.deleteProduct(productId);
            return ResponseEntity.ok(new ApiResponse("Product deleted successfully", true));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(new ApiResponse(e.getMessage(), false), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductDto> getProduct(
            @NotNull @Min(value = 0L, message = "Product id cannot be negative") @PathVariable Long productId
    ) {
        ProductDto productDto = this.productService.getProductById(productId);
        return ResponseEntity.ok(productDto);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDto>> getProductsByNameOrDesc(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size,
            @RequestParam String searchKey
    ) {
        List<ProductDto> productsByName = this.productService.getProductsByNameOrDesc(page, size, searchKey);
        return (productsByName == null || productsByName.isEmpty()) ?
                new ResponseEntity<>(HttpStatus.NO_CONTENT) :
                ResponseEntity.ok(productsByName);
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        List<ProductDto> allProducts = this.productService.getAllProducts();
        return ResponseEntity.ok(allProducts);
    }

    @GetMapping("/page")
    public ResponseEntity<Page<ProductDto>> getAllProductsByPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ) {
        Page<ProductDto> allProducts = this.productService.getAllProductsPerPage(page, size, sortBy, sortOrder);
        return ResponseEntity.ok(allProducts);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductDto>> getAllProductsByCategory(@PathVariable long categoryId) {
        List<ProductDto> allProducts = this.productService.getAllProductsByCategory(categoryId);
        allProducts.forEach(productDto -> productDto.setQtyInStock(0));
        return ResponseEntity.ok(allProducts);
    }

    @GetMapping("/category/{categoryId}/page")
    public ResponseEntity<Page<ProductDto>> getAllProductsByCategoryByPage(
            @PathVariable long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "productId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder
    ) {
        Page<ProductDto> allProducts = this.productService.getAllProductsByCategoryPerPage(
                categoryId, page, size, sortBy, sortOrder
        );
        return ResponseEntity.ok(allProducts);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTotalProductsCount() {
        return ResponseEntity.ok(this.productService.getTotalProductsCount());
    }
}
