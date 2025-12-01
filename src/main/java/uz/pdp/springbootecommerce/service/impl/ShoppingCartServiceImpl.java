package uz.pdp.springbootecommerce.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.Customer;
import uz.pdp.springbootecommerce.entities.ShoppingCart;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CustomerRepo;
import uz.pdp.springbootecommerce.repo.ShoppingCartItemRepo;
import uz.pdp.springbootecommerce.repo.ShoppingCartRepo;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartItemService;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartService;

import java.util.List;
import java.util.Optional;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.CUSTOMER;
import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.SHOPPING_CART;

@Service
@AllArgsConstructor
@Transactional
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartRepo shoppingCartRepo;
    private final CustomerRepo customerRepo;
    private final ShoppingCartItemRepo shoppingCartItemRepo;
    private final ShoppingCartItemService shoppingCartItemService;

    @Override
    public ShoppingCart createCart(ShoppingCartDto shoppingCartDto) {
        ShoppingCart shoppingCart = dtoToShoppingCart(shoppingCartDto);
        shoppingCart.setShoppingCartItems(null);
        shoppingCart.setCustomer(shoppingCart.getCustomer());
        try {
            return shoppingCartRepo.save(shoppingCart);
        } catch (Exception ex) {
            throw new APIException(ex.getMessage());
        }
    }

    @Override
    public ShoppingCartDto createCartWithItems(ShoppingCartDto shoppingCartDto) {
        List<ShoppingCartItemDto> shoppingCartItemDtos = shoppingCartDto.getShoppingCartItems();
        shoppingCartDto.setShoppingCartItems(null);
        ShoppingCart savedShoppingCart;
        Optional<ShoppingCart> shoppingCart = shoppingCartRepo.findByCustomer_CustomerId(shoppingCartDto.getCustomerId());
        savedShoppingCart = shoppingCart.orElseGet(() -> createCart(shoppingCartDto));
        List<ShoppingCartItem> savedShoppingCartItems = shoppingCartItemRepo
                .saveAll(shoppingCartItemDtos.stream()
                .map(shoppingCartItemDto -> {
                    shoppingCartItemDto.setCartId(savedShoppingCart.getCartId());
                    return shoppingCartItemService.convertToShoppingCartItem(shoppingCartItemDto);
                }).toList()
        );
        savedShoppingCart.setShoppingCartItems(savedShoppingCartItems);
        updateShoppingCartTotalAndDiscount(savedShoppingCart);
        try {
            ShoppingCart updatedShoppingCart = shoppingCartRepo.save(savedShoppingCart);
            return shoppingCartToDto(updatedShoppingCart);
        } catch (Exception e) {
            throw new APIException(e.getMessage());
        }
    }

    @Override
    public ShoppingCartDto addOrUpdateItemInCart(ShoppingCartItemDto shoppingCartItemDto) {
        ShoppingCart shoppingCart = shoppingCartRepo.findById(shoppingCartItemDto.getCartId())
                .orElseThrow(() -> new ResourceNotFoundException(SHOPPING_CART.getValue(), "id", shoppingCartItemDto.getCartId()));
        ShoppingCartItem shoppingCartItem = shoppingCart.getShoppingCartItems().stream()
                .filter(item -> item.getProduct().getProductId() == shoppingCartItemDto.getProduct().getProductId())
                .findFirst()
                .orElseGet(() -> {
                    ShoppingCartItem shoppingCartItem1 = shoppingCartItemService.convertToShoppingCartItem(shoppingCartItemDto);
                    shoppingCart.getShoppingCartItems().add(shoppingCartItem1);
                    return shoppingCartItem1;
                });
        shoppingCartItem.setQuantity(shoppingCartItemDto.getQuantity());
        shoppingCartItemRepo.save(shoppingCartItem);
        updateShoppingCartTotalAndDiscount(shoppingCart);
        shoppingCartRepo.save(shoppingCart);
        return shoppingCartToDto(shoppingCart);
    }

    @Override
    public void deleteCart(Long customerId) {
        try{
            shoppingCartRepo.deleteByCustomer_CustomerId(customerId);
        } catch (Exception e) {
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ShoppingCartDto getCart(Long customerId) {
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER.getValue(), "customerId", customerId));
        ShoppingCart shoppingCart = Optional.ofNullable(customer.getShoppingCart())
                .orElseThrow(() -> new ResourceNotFoundException(SHOPPING_CART.getValue(), "customerId", customerId));
        return shoppingCartToDto(shoppingCart);
    }

    private void updateShoppingCartTotalAndDiscount(ShoppingCart shoppingCart) {
        double total = 0;
        double discount = 0;
        for (ShoppingCartItem item : shoppingCart.getShoppingCartItems()) {
            total += item.getProduct().getPrice() * item.getQuantity();
            discount += item.getProduct().getDiscount() * item.getProduct().getPrice() / 100 * item.getQuantity();
        }
        shoppingCart.setTotal(total);
        shoppingCart.setDiscount(discount);
    }

    @Override
    public ShoppingCart convertToShoppingCart(ShoppingCartDto shoppingCartDto) {
        return dtoToShoppingCart(shoppingCartDto);
    }

    private ShoppingCart dtoToShoppingCart(ShoppingCartDto shoppingCartDto){
       ShoppingCart shoppingCart = new ShoppingCart();
       shoppingCart.setCartId(shoppingCartDto.getCartId());
       Customer customer = customerRepo.findById(shoppingCartDto.getCustomerId())
               .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", shoppingCartDto.getCustomerId()));
       shoppingCart.setCustomer(customer);
        if ( shoppingCartDto.getShoppingCartItems() != null &&  !shoppingCartDto.getShoppingCartItems().isEmpty()) {
            shoppingCart.setShoppingCartItems(
                    shoppingCartDto.getShoppingCartItems().stream()
                            .map(shoppingCartItemService::convertToShoppingCartItem)
                            .toList()
            );
        }
        return shoppingCart;
    }

    private ShoppingCartDto shoppingCartToDto(ShoppingCart shoppingCart){
        ShoppingCartDto shoppingCartDto = new ShoppingCartDto();
        shoppingCartDto.setCartId(shoppingCart.getCartId());
        shoppingCartDto.setCustomerId(shoppingCart.getCustomer().getCustomerId());
        shoppingCartDto.setShoppingCartItems(
                shoppingCart.getShoppingCartItems().stream()
                        .map(shoppingCartItemService::convertToShoppingCartItemDto)
                        .toList()
        );
        shoppingCartDto.setTotal(shoppingCart.getTotal());
        shoppingCartDto.setDiscount(shoppingCart.getDiscount());
        return shoppingCartDto;
    }

}