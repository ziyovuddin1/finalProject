package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartService;
/*

@Validated
@RestController
@RequestMapping("/api/v1/shopping-cart")
@RequiredArgsConstructor
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    @PostMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<ShoppingCartDto> createShoppingCart(
            @PathVariable Long customerId,
            @RequestBody @Valid ShoppingCartDto shoppingCartDto
    ) {
        shoppingCartDto.setCustomerId(customerId);
        ShoppingCartDto shoppingCart = shoppingCartService.createCartWithItems(shoppingCartDto);
        return ResponseEntity.ok(shoppingCart);
    }

    @PutMapping("/{cartId}")
    @PreAuthorize("hasRole('USER') or @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartDto> updateCart(
            @PathVariable long cartId,
            @RequestBody @Valid ShoppingCartItemDto shoppingCartItemDto
    ) {
        shoppingCartItemDto.setCartId(cartId);
        ShoppingCartDto shoppingCart = shoppingCartService.addOrUpdateItemInCart(shoppingCartItemDto);
        return ResponseEntity.ok(shoppingCart);
    }

    @DeleteMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<Void> deleteShoppingCart(@PathVariable long customerId) {
        shoppingCartService.deleteCart(customerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/customer/{customerId}")
    @PostAuthorize("hasRole('ADMIN') or @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<ShoppingCartDto> getShoppingCart(@PathVariable long customerId) {
        ShoppingCartDto shoppingCart = shoppingCartService.getCart(customerId);
        return ResponseEntity.ok(shoppingCart);
    }
}
*/

@RestController
@RequestMapping("/api/v1/shopping-cart")
@RequiredArgsConstructor
public class ShoppingCartController {

    private final ShoppingCartService shoppingCartService;

    @PostMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<ShoppingCartDto> createShoppingCart(
            @PathVariable Long customerId,
            @RequestBody @Valid ShoppingCartDto shoppingCartDto
    ) {
        shoppingCartDto.setCustomerId(customerId);
        ShoppingCartDto cart = shoppingCartService.createCartWithItems(shoppingCartDto);
        return ResponseEntity.status(201).body(cart);
    }

    @PutMapping("/{cartId}")
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<ShoppingCartDto> updateCart(
            @PathVariable long cartId,
            @RequestBody @Valid ShoppingCartItemDto itemDto
    ) {
        itemDto.setCartId(cartId);
        ShoppingCartDto cart = shoppingCartService.addOrUpdateItemInCart(itemDto);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<Void> deleteShoppingCart(@PathVariable long customerId) {
        shoppingCartService.deleteCart(customerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<ShoppingCartDto> getShoppingCart(@PathVariable long customerId) {
        ShoppingCartDto cart = shoppingCartService.getCart(customerId);
        return ResponseEntity.ok(cart);
    }
}

