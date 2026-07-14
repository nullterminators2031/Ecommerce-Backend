package com.ecommerce.api.controller;

import com.ecommerce.api.config.UserPrincipal;
import com.ecommerce.api.dto.OrderDto;
import com.ecommerce.api.dto.OrderRequest;
import com.ecommerce.api.service.OrderService;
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
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Order placement and history for the authenticated user")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "Place an order",
            description = "Creates an order from the authenticated user's current cart. The request body is "
                    + "optional and may carry additional order details such as a shipping address.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order placed; order details returned"),
            @ApiResponse(responseCode = "400", description = "Cart is empty or order is invalid"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    })
    @PostMapping
    public ResponseEntity<OrderDto> placeOrder(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal,
                                               @RequestBody(required = false) OrderRequest request) {
        OrderDto orderDto = orderService.placeOrder(userPrincipal.getId(), request);
        return ResponseEntity.ok(orderDto);
    }

    @Operation(summary = "List the user's orders",
            description = "Returns all orders previously placed by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    })
    @GetMapping
    public ResponseEntity<List<OrderDto>> getOrders(@Parameter(hidden = true) @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<OrderDto> orders = orderService.getOrdersForUser(userPrincipal.getId());
        return ResponseEntity.ok(orders);
    }
}
