package uz.pdp.springbootecommerce.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import uz.pdp.springbootecommerce.dtos.ShoppingCartDto;
import uz.pdp.springbootecommerce.dtos.ShoppingCartItemDto;
import uz.pdp.springbootecommerce.service.interfaces.ShoppingCartService;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Validated
@RestController
@RequestMapping("/api/v1/shopping-cart")
@RequiredArgsConstructor
public class ShoppingCartController {

    private static final String CART_ITEMS = "cart-items";
    private final ShoppingCartService shoppingCartService;

    @PostMapping({"/customer/{customerId}"})
    @PreAuthorize("hasRole('USER') and @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<EntityModel<ShoppingCartDto>> createShoppingCart(
            @PathVariable long customerId,
            @RequestBody
            @Valid ShoppingCartDto shoppingCartDto
    ) {
        shoppingCartDto.setCustomerId(customerId);
        ShoppingCartDto shoppingCart = shoppingCartService.createCartWithItems(shoppingCartDto);
        EntityModel<ShoppingCartDto> shoppingCartDtoEntityModel = EntityModel.of(
                shoppingCart,
                linkTo(methodOn(this.getClass()).getShoppingCart(shoppingCart.getCustomerId())).withSelfRel(),
                linkTo(methodOn(ShoppingCartItemController.class).getAllShoppingCartItems(shoppingCart.getCartId())).withRel(CART_ITEMS)
        );
        return ResponseEntity.ok(shoppingCartDtoEntityModel);
    }

    @PutMapping("/{cartId}")
    @PreAuthorize("hasRole('USER') or @shoppingCartSecurity.isCartOwnerByCartId(#cartId)")
    public ResponseEntity<EntityModel<ShoppingCartDto>> updateCart(
            @PathVariable long cartId,
            @RequestBody @Valid ShoppingCartItemDto shoppingCartItemDto
    ) {
        shoppingCartItemDto.setCartId(cartId);
        ShoppingCartDto shoppingCart = shoppingCartService.addOrUpdateItemInCart(shoppingCartItemDto);
        EntityModel<ShoppingCartDto> shoppingCartDtoEntityModel = EntityModel.of(
                shoppingCart,
                linkTo(methodOn(this.getClass()).getShoppingCart(cartId)).withSelfRel(),
                linkTo(methodOn(ShoppingCartItemController.class).getAllShoppingCartItems(shoppingCart.getCartId())).withRel(CART_ITEMS)
        );
        return ResponseEntity.ok(shoppingCartDtoEntityModel);
    }

    @DeleteMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN') or @shoppingCartSecurity.isCartOwner(#customerId)")
    public ResponseEntity<Void> deleteShoppingCart(
            @PathVariable long customerId
    ) {
        shoppingCartService.deleteCart(customerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/customer/{customerId}")
    @PostAuthorize("hasRole('ADMIN') or @shoppingCartSecurity.isCartOwner(returnObject.body.content.customerId)")
    public ResponseEntity<EntityModel<ShoppingCartDto>> getShoppingCart(
            @PathVariable long customerId
    ) {
        ShoppingCartDto shoppingCart = shoppingCartService.getCart(customerId);
        EntityModel<ShoppingCartDto> shoppingCartDtoEntityModel = EntityModel.of(
                shoppingCart,
                linkTo(methodOn(this.getClass()).getShoppingCart(customerId)).withSelfRel(),
                linkTo(methodOn(ShoppingCartItemController.class).getAllShoppingCartItems(shoppingCart.getCartId())).withRel(CART_ITEMS)
        );
        return ResponseEntity.ok(shoppingCartDtoEntityModel);
    }
}