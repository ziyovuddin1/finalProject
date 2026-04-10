package uz.pdp.springbootecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.entities.Customer;
import uz.pdp.springbootecommerce.entities.Product;
import uz.pdp.springbootecommerce.entities.ShoppingCart;
import uz.pdp.springbootecommerce.entities.ShoppingCartItem;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CustomerRepo;
import uz.pdp.springbootecommerce.repo.ProductRepo;
import uz.pdp.springbootecommerce.repo.ShoppingCartItemRepo;
import uz.pdp.springbootecommerce.repo.ShoppingCartRepo;
import uz.pdp.springbootecommerce.service.interfaces.ProductService;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartItemService;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static uz.pdp.springbootecommerce.utils.AppConstant.RELATIONS.SHOPPING_CART;

@Service
@RequiredArgsConstructor
public class ShoppingCartServiceImpl implements ShoppingCartService {

    private final ShoppingCartRepo shoppingCartRepo;
    private final CustomerRepo customerRepo;
    private final ShoppingCartItemRepo shoppingCartItemRepo;
    private final ShoppingCartItemService shoppingCartItemService;
    private final ProductRepo productRepo;
    private final ProductService productService;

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
    @Transactional
    public ShoppingCartDto createCartWithItems(ShoppingCartDto shoppingCartDto) {
        Customer customer = customerRepo.findById(shoppingCartDto.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", shoppingCartDto.getCustomerId()));

        // 🔹 Yangi qo‘shishdan oldin tekshirish
        Optional<ShoppingCart> existingCartOpt = shoppingCartRepo.findByCustomer_CustomerId(customer.getCustomerId());
        if (existingCartOpt.isPresent()) {
            // Mavjud cartni qaytarish yoki itemlarni unga qo‘shish
            ShoppingCart existingCart = existingCartOpt.get();

            // Agar kerak bo‘lsa, itemlarni yangilash
            for (ShoppingCartItemDto itemDto : shoppingCartDto.getShoppingCartItems()) {
                Product product = productRepo.findById(itemDto.getProduct().getProductId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemDto.getProduct().getProductId()));

                // Mavjud cart itemni topish yoki yangisini qo'shish
                Optional<ShoppingCartItem> existingItemOpt = existingCart.getShoppingCartItems().stream()
                        .filter(i -> i.getProduct().getProductId().equals(product.getProductId()))
                        .findFirst();

                ShoppingCartItem itemEntity;
                if (existingItemOpt.isPresent()) {
                    itemEntity = existingItemOpt.get();
                    itemEntity.setQuantity(itemEntity.getQuantity() + itemDto.getQuantity());
                } else {
                    itemEntity = new ShoppingCartItem();
                    itemEntity.setShoppingCart(existingCart);
                    itemEntity.setProduct(product);
                    itemEntity.setQuantity(itemDto.getQuantity());
                    existingCart.getShoppingCartItems().add(itemEntity);
                }
                shoppingCartItemRepo.save(itemEntity);
            }

            updateShoppingCartTotalAndDiscount(existingCart);
            shoppingCartRepo.save(existingCart);

            return shoppingCartToDto(existingCart);
        }

        // 🔹 Agar cart mavjud bo‘lmasa, yangi yaratish
        ShoppingCart cartEntity = new ShoppingCart();
        cartEntity.setCustomer(customer);
        cartEntity.setTotal(shoppingCartDto.getTotal());
        cartEntity.setDiscount(shoppingCartDto.getDiscount());

        ShoppingCart savedCart = shoppingCartRepo.save(cartEntity);

        // Itemlar qo'shish
        for (ShoppingCartItemDto itemDto : shoppingCartDto.getShoppingCartItems()) {
            Product product = productRepo.findById(itemDto.getProduct().getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemDto.getProduct().getProductId()));

            ShoppingCartItem itemEntity = new ShoppingCartItem();
            itemEntity.setShoppingCart(savedCart);
            itemEntity.setProduct(product);
            itemEntity.setQuantity(itemDto.getQuantity());

            shoppingCartItemRepo.save(itemEntity);
        }

        return shoppingCartToDto(savedCart);
    }


    @Override
    @Transactional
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
    @Transactional
    public void deleteCart(Long customerId) {
        ShoppingCart cart = shoppingCartRepo.findByCustomer_CustomerIdFetchItems(customerId)
                .orElseThrow(() -> new RuntimeException(
                        "Shopping cart not found for customer id: " + customerId));

        // 2. Avval shopping cart items ni o'chiramiz
        shoppingCartRepo.deleteAllByShoppingCart_CartId(cart.getCartId());

        // 3. So'ngra shopping cartni o'chiramiz
        shoppingCartRepo.delete(cart);
    }


    @Override
    @Transactional(readOnly = true)
    public ShoppingCartDto getCart(Long customerId) {
        ShoppingCart cart = shoppingCartRepo.findByCustomer_CustomerIdFetchItems(customerId)
                .orElseGet(() -> {
                    ShoppingCart newCart = new ShoppingCart();
                    newCart.setCustomer(customerRepo.findById(customerId)
                            .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", customerId)));
                    newCart.setTotal(0.0);
                    newCart.setDiscount(0.0);
                    return shoppingCartRepo.save(newCart);
                });
        return shoppingCartToDto(cart);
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

    @Override
    @Transactional
    public ShoppingCart getCartByUserId(Long userId) {
        Customer customer = customerRepo.findByUser_UserId(userId);
        if (customer == null)
            throw new ResourceNotFoundException("Customer", "userId", userId);

        Optional<ShoppingCart> optionalCart = shoppingCartRepo.findByCustomer_CustomerIdFetchItems(customer.getCustomerId());
        if (optionalCart.isPresent()) return optionalCart.get();

        // Yangi cart yaratish
        ShoppingCart cart = new ShoppingCart();
        cart.setCustomer(customer);
        cart.setShoppingCartItems(new ArrayList<>());
        return shoppingCartRepo.save(cart);
    }

    @Override
    public void createCart(ShoppingCart cart) {
        if (cart == null) throw new IllegalArgumentException("Cart cannot be null");
        shoppingCartRepo.save(cart);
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
