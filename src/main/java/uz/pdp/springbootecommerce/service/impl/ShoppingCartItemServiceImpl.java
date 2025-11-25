package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.Product;
import uz.pdp.springbootecommerce.entities.ShoppingCart;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.ShoppingCartItemRepo;
import uz.pdp.springbootecommerce.repo.ShoppingCartRepo;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartItemService;

import java.util.List;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.SHOPPING_CART;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.SHOPPING_CART_ITEM;

@Service
@AllArgsConstructor
@Transactional
public class ShoppingCartItemServiceImpl implements ShoppingCartItemService {

    private final ShoppingCartItemRepo shoppingCartItemRepo;
    private final ProductService productService;
    private final ShoppingCartRepo shoppingCartRepo;

    @Override
    public ShoppingCartItemDto createShoppingCartItem(ShoppingCartItemDto shoppingCartItemDto) {
        ShoppingCartItem savedCartItem = shoppingCartItemRepo.save(convertToShoppingCartItem(shoppingCartItemDto));
        savedCartItem.getShoppingCart().getShoppingCartItems().add(savedCartItem);
        savedCartItem.getShoppingCart().calculateTotalAndDiscount();
        ShoppingCart savedShoppingCart = shoppingCartRepo.save(savedCartItem.getShoppingCart());
        savedCartItem.setShoppingCart(savedShoppingCart);
        return convertToShoppingCartItemDto(savedCartItem);
    }

    @Override
    public List<ShoppingCartItemDto> createShoppingCartWithAllItems(List<ShoppingCartItemDto> shoppingCartItemDtos) {
        List<ShoppingCartItem> savedShoppingCartItems = shoppingCartItemRepo.saveAll(
                shoppingCartItemDtos.stream()
                        .map(this::shoppingCartItemDtoToEntity)
                        .toList()
        );
        savedShoppingCartItems.get(0).getShoppingCart().calculateTotalAndDiscount();
        ShoppingCart savedShoppingCart = shoppingCartRepo.save(savedShoppingCartItems.get(0).getShoppingCart());
        return savedShoppingCartItems.stream()
                .map(shoppingCartItem -> {
                    shoppingCartItem.setShoppingCart(savedShoppingCart);
                    return shoppingCartItemToDto(shoppingCartItem);
                })
                .toList();
    }

    @Override
    public ShoppingCartItemDto updateShoppingCartItem(ShoppingCartItemDto shoppingCartItemDto) {
        ShoppingCart shoppingCart = shoppingCartRepo.findById(shoppingCartItemDto.getCartId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        SHOPPING_CART.getValue(),
                        "cartId",
                        shoppingCartItemDto.getCartId()
                ));
        return shoppingCartItemRepo.findById(shoppingCartItemDto.getCartItemId())
                .map(shoppingCartItem -> {
                    ProductDto product = productService.getProductById(shoppingCartItemDto.getProduct().getProductId());
                    shoppingCartItem.setProduct(productService.productDtoToEntity(product));
                    shoppingCartItem.setShoppingCart(shoppingCart);
                    shoppingCartItem.setQuantity(shoppingCartItemDto.getQuantity());
                    ShoppingCartItem savedShoppingCartItem = shoppingCartItemRepo.save(shoppingCartItem);
                    shoppingCart.getShoppingCartItems().stream()
                                    .filter(item -> item.getCartItemId() == savedShoppingCartItem.getCartItemId())
                                    .findFirst()
                                            .ifPresentOrElse(
                                                    item -> {
                                                        item.setCartItemId(savedShoppingCartItem.getCartItemId());
                                                        item.setProduct(savedShoppingCartItem.getProduct());
                                                        item.setQuantity(savedShoppingCartItem.getQuantity());
                                                        item.setCreatedAt(savedShoppingCartItem.getCreatedAt());
                                                        item.setUpdatedAt(savedShoppingCartItem.getUpdatedAt());
                                                        item.setShoppingCart(shoppingCart);
                                                    },
                                                    () -> {
                                                        throw new ResourceNotFoundException(
                                                                SHOPPING_CART_ITEM.getValue(),
                                                                "cartItemId",
                                                                savedShoppingCartItem.getCartItemId()
                                                        );
                                                    }
                                            );
                    shoppingCart.calculateTotalAndDiscount();
                    ShoppingCart savedShoppingCart = shoppingCartRepo.save(shoppingCart);
                    savedShoppingCartItem.setShoppingCart(savedShoppingCart);
                    return shoppingCartItemToDto(savedShoppingCartItem);
                })
                .orElseThrow(() -> new ResourceNotFoundException(
                        SHOPPING_CART_ITEM.getValue(),
                        "cartItemId",
                        shoppingCartItemDto.getCartItemId()
                ));
    }

    @Override
    public void deleteShoppingCartItem(long cartItemId) {
        this.shoppingCartItemRepo.findById(cartItemId)
                .ifPresentOrElse(orderItem -> {
                    orderItem.getShoppingCart().getShoppingCartItems().remove(orderItem);
                    this.shoppingCartItemRepo.deleteById(cartItemId);
                    orderItem.getShoppingCart().calculateTotalAndDiscount();
                    this.shoppingCartRepo.save(orderItem.getShoppingCart());
                }, () -> {
                    throw new ResourceNotFoundException(SHOPPING_CART_ITEM.getValue(), "cartItemId", cartItemId);
                });
    }

    @Override
    public void deleteAllShoppingCartItems(long cartId) {
        shoppingCartItemRepo.deleteAllByShoppingCartCartId(cartId);
        shoppingCartRepo.findById(cartId)
                .ifPresentOrElse(
                        shoppingCart -> {
                            shoppingCart.setShoppingCartItems(null);
                            shoppingCart.calculateTotalAndDiscount();
                            shoppingCartRepo.save(shoppingCart);
                        },
                        () -> {
                            throw new ResourceNotFoundException(
                                    SHOPPING_CART.getValue(),
                                    "cartId",
                                    cartId
                            );
                        }
                );
    }

    @Override
    @Transactional(readOnly = true)
    public ShoppingCartItemDto getShoppingCartItem(long cartItemId) {
        return shoppingCartItemRepo.findById(cartItemId)
                .map(this::shoppingCartItemToDto)
                .orElseThrow(() -> new ResourceNotFoundException(
                        SHOPPING_CART_ITEM.getValue(),
                        "cartItemId",
                        cartItemId
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShoppingCartItemDto> getAllShoppingCartItems(long cartId) {
        return shoppingCartItemRepo.findAllByShoppingCartCartId(cartId)
                .stream()
                .map(this::shoppingCartItemToDto)
                .toList();
    }

    @Override
    public ShoppingCartItem convertToShoppingCartItem(ShoppingCartItemDto shoppingCartItemDto) {
        return shoppingCartItemDtoToEntity(shoppingCartItemDto);
    }

    @Override
    public ShoppingCartItemDto convertToShoppingCartItemDto(ShoppingCartItem shoppingCartItem) {
        return shoppingCartItemToDto(shoppingCartItem);
    }

    private ShoppingCartItemDto shoppingCartItemToDto(ShoppingCartItem shoppingCartItem) {
        ShoppingCartItemDto shoppingCartItemDto = new ShoppingCartItemDto();
        shoppingCartItemDto.setCartItemId(shoppingCartItem.getCartItemId());
        shoppingCartItemDto.setProduct(productService.productEntityToDto(shoppingCartItem.getProduct()));
        shoppingCartItemDto.setCartId(shoppingCartItem.getShoppingCart().getCartId());
        shoppingCartItemDto.setQuantity(shoppingCartItem.getQuantity());
        return shoppingCartItemDto;
    }

    private ShoppingCartItem shoppingCartItemDtoToEntity(ShoppingCartItemDto shoppingCartItemDto) {
        ShoppingCartItem shoppingCartItem = new ShoppingCartItem();
        shoppingCartItem.setCartItemId(shoppingCartItemDto.getCartItemId());
        shoppingCartRepo.findById(shoppingCartItemDto.getCartId())
                        .ifPresentOrElse(
                                shoppingCartItem::setShoppingCart,
                                () -> {
                                    throw new ResourceNotFoundException(
                                            SHOPPING_CART.getValue(),
                                            "cartId",
                                            shoppingCartItemDto.getCartId()
                                    );
                                }
                        );
        shoppingCartItem.setQuantity(shoppingCartItemDto.getQuantity());
        Product product = productService.productDtoToEntity(productService.getProductById(shoppingCartItemDto.getProduct().getProductId()));
        shoppingCartItem.setProduct(product);
        return shoppingCartItem;
    }
}