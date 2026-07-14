package com.ecommerce.api.controller;

import com.ecommerce.api.config.UserPrincipal;
import com.ecommerce.api.dto.AddToCartRequest;
import com.ecommerce.api.dto.CartDto;
import com.ecommerce.api.dto.UpdateCartRequest;
import com.ecommerce.api.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart", description = "Shopping cart management for the authenticated user")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    @Autowired
    private CartService cartService;

    @Operation(summary = "Get the current user's cart",
            description = "Returns the shopping cart belonging to the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    })
    @GetMapping
    public ResponseEntity<CartDto> getCart(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {
        CartDto cartDto = cartService.getCartDto(userPrincipal.getId());
        return ResponseEntity.ok(cartDto);
    }

    @Operation(summary = "Add an item to the cart",
            description = "Adds the given product and quantity to the authenticated user's cart.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item added; updated cart returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    @PostMapping("/add")
    public ResponseEntity<CartDto> addToCart(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal,
                                             @RequestBody AddToCartRequest request) {
        CartDto cartDto = cartService.addToCart(userPrincipal.getId(), request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(cartDto);
    }

    @Operation(summary = "Update a cart item's quantity",
            description = "Updates the quantity of an existing cart item for the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quantity updated; updated cart returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    @PutMapping("/update")
    public ResponseEntity<CartDto> updateCartQuantity(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal,
                                                    @RequestBody UpdateCartRequest request) {
        CartDto cartDto = cartService.updateCartQuantity(userPrincipal.getId(), request.getCartItemId(), request.getQuantity());
        return ResponseEntity.ok(cartDto);
    }

    @Operation(summary = "Remove an item from the cart",
            description = "Removes the cart item with the given id from the authenticated user's cart.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item removed; updated cart returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<CartDto> removeCartItem(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal,
                                                 @Parameter(description = "Identifier of the cart item to remove", example = "1")
                                                 @PathVariable Long id) {
        CartDto cartDto = cartService.removeCartItem(userPrincipal.getId(), id);
        return ResponseEntity.ok(cartDto);
    }
}
