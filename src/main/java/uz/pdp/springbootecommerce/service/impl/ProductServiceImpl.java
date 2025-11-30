package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.entities.Category;
import uz.pdp.springbootecommerce.entities.Product;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CategoryRepo;
import uz.pdp.springbootecommerce.repo.ProductRepo;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;

import java.util.List;
import java.util.Optional;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CATEGORY;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.PRODUCT;

@Service
@AllArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepo productRepo;
    private final ModelMapper modelMapper;
    private final CategoryRepo categoryRepo;

    @Override
    public ProductDto createProduct(ProductDto productDto) {

        Product product = dtoToProduct(productDto);

        product.setCategory(this.categoryRepo.findById(productDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        CATEGORY.getValue(), "id" , productDto.getCategoryId()
                        )
                )
        );
        product.setSku(product.getCategory().getName().substring(0, 3)
                .concat("-")
                .concat(product.getName().substring(0, 5).replace(" ", "X"))
                .concat("-")
                .concat(product.getDesc().substring(0, 3).replace(" ", "X"))
        );

        Product addedProduct = this.productRepo.save(product);

        return productToDto(addedProduct);
    }

    @Override
    public ProductDto updateProduct(ProductDto productDto, Long productId) {
        Product product = dtoToProduct(productDto);
        Product productInDB = this.productRepo.findById(productId).
                orElseThrow(() -> new ResourceNotFoundException(
                        PRODUCT.getValue(), "id" , productId));
        productInDB.setName(product.getName());
        productInDB.setImage(product.getImage());
        productInDB.setDesc(product.getDesc());
        productInDB.setPrice(product.getPrice());
        productInDB.setQtyInStock(product.getQtyInStock());
        Optional<Category> categoryOptional = categoryRepo.findById(product.getCategory().getCategoryId());
        categoryOptional.ifPresentOrElse(
                productInDB::setCategory,
                () -> {
                    throw new ResourceNotFoundException(
                            CATEGORY.getValue(), "id", product.getCategory().getCategoryId()
                    );
                }
        );

        this.productRepo.save(productInDB);

        return productToDto(productInDB);
    }
    @Override
    public void deleteProduct(Long productId) throws IllegalArgumentException {
        this.productRepo.deleteById(productId);
    }

    @Override
    public List<ProductDto> getAllProducts() {
        return this.productRepo.findAll(Sort.by("productId")).stream()
                .map(this::productToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getAllProductsPerPage(int page, int size, String sortBy, String sortOrder) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy));
        Page<Product> productsPage = productRepo.findAll(pageRequest);
        return productsPage.map(this::productToDto);
    }


    @Override
    @Transactional(readOnly = true)
    public ProductDto getProductById(Long productId) {
        return productToDto(
                this.productRepo.findById(productId).
                orElseThrow(() -> new ResourceNotFoundException(
                        PRODUCT.getValue(), "id", productId)
                )
        );
    }

    @Override
    public List<ProductDto> getProductsByNameOrDesc(int page, int size, String searchKey) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return this.productRepo.findByNameIsContainingIgnoreCaseOrDescContainingIgnoreCase(searchKey, searchKey, pageRequest)
                .stream()
                .map(this::productToDto)
                .toList();
    }

    @Override
    public List<ProductDto> getAllProductsByCategory(long categoryId) {
        return this.productRepo.findByCategoryCategoryId(categoryId)
                .stream()
                .map(this::productToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDto> getAllProductsByCategoryPerPage(long categoryId, int page, int size, String sortBy, String sortOrder) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sortOrder), sortBy));
        Page<Product> productsPage = productRepo.findByCategoryCategoryId(categoryId, pageRequest);
        return productsPage.map(this::productToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getTotalProductsCount() {
        return this.productRepo.count();
    }

    @Override
    public Product productDtoToEntity(ProductDto productDto) {
        return dtoToProduct(productDto);
    }


    @Override
    public ProductDto productEntityToDto(Product product) {
        return productToDto(product);
    }

    @Override
    public List<ProductDto> getProductsByCategory(Long categoryId) {
        return this.productRepo.findByCategoryCategoryId(categoryId)
                .stream()
                .map(this::productToDto)
                .toList();
    }

    private Product dtoToProduct(ProductDto productDto){
        return this.modelMapper.map(productDto, Product.class);
    }

    private ProductDto productToDto(Product product)
    {
        return this.modelMapper.map(product, ProductDto.class);
    }

}