package com.example.ecommerce.cart;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.cart.CartItemDtos.CartItemResponse;
import com.example.ecommerce.cart.CartItemDtos.CreateCartItemRequest;
import com.example.ecommerce.cart.CartItemDtos.UpdateCartItemRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/carts/{cartId}/items")
public class CartItemController {

    private final CartItemService service;

    public CartItemController(CartItemService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CartItemResponse> create(
            @PathVariable Long cartId, @Valid @RequestBody CreateCartItemRequest request) {
        CartItemResponse created = service.create(cartId, request);
        return ResponseEntity.created(URI.create("/api/carts/" + cartId + "/items/" + created.id()))
                .body(created);
    }

    @GetMapping
    public List<CartItemResponse> list(@PathVariable Long cartId) {
        return service.list(cartId);
    }

    @GetMapping("/{itemId}")
    public CartItemResponse get(@PathVariable Long cartId, @PathVariable Long itemId) {
        return service.get(cartId, itemId);
    }

    @PutMapping("/{itemId}")
    public CartItemResponse update(
            @PathVariable Long cartId, @PathVariable Long itemId, @Valid @RequestBody UpdateCartItemRequest request) {
        return service.update(cartId, itemId, request);
    }

    @PatchMapping("/{itemId}")
    public CartItemResponse patch(
            @PathVariable Long cartId, @PathVariable Long itemId, @Valid @RequestBody UpdateCartItemRequest request) {
        return service.update(cartId, itemId, request);
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> delete(@PathVariable Long cartId, @PathVariable Long itemId) {
        service.delete(cartId, itemId);
        return ResponseEntity.noContent().build();
    }
}
