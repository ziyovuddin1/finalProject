package uz.pdp.springbootecommerce.service.interfaces;

import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.entities.Product;

import java.util.List;

public interface ProductService {

    ProductDto createProduct(ProductDto productDto);

    ProductDto updateProduct(ProductDto productDto , Long productId);

    List<ProductDto> getAllProducts();

    Page<ProductDto> getAllProductsPerPage(int page, int size, String sortBy, String sortOrder);

    ProductDto getProductById(Long productId);

    void deleteProduct(Long productId);

    List<ProductDto> getProductsByNameOrDesc(int page, int size, String searchKey);

    List<ProductDto> getAllProductsByCategory(Long categoryId);

    Page<ProductDto> getAllProductsByCategoryPerPage(long categoryId, int page, int size, String sortBy, String sortOrder);

    Long getTotalProductsCount();

    Product productDtoToEntity(ProductDto productDto);

    ProductDto productEntityToDto(Product product);

    List<ProductDto> getProductsByCategory(Long categoryId);

    void editProductCount(@Min(value = 0, message = "Product quantity cannot be negative") Long quantity, Long quantity1);
}