package com.example.ecommerce.cart;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.cart.CartDtos.CartResponse;
import com.example.ecommerce.cart.CartDtos.CreateCartRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CartResponse> create(@Valid @RequestBody CreateCartRequest request) {
        CartResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/carts/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public CartResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
