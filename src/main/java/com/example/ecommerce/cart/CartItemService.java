package com.example.ecommerce.cart;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.cart.CartItemDtos.CartItemResponse;
import com.example.ecommerce.cart.CartItemDtos.CreateCartItemRequest;
import com.example.ecommerce.cart.CartItemDtos.UpdateCartItemRequest;
import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;

@Service
@Transactional
public class CartItemService {

    private final CartItemRepository repository;
    private final CartService cartService;
    private final ProductService productService;

    public CartItemService(CartItemRepository repository, CartService cartService, ProductService productService) {
        this.repository = repository;
        this.cartService = cartService;
        this.productService = productService;
    }

    public CartItemResponse create(Long cartId, CreateCartItemRequest request) {
        Cart cart = cartService.findOrThrow(cartId);
        Product product = productService.findOrThrow(request.productId());

        CartItem item = repository.findByCartIdAndProductId(cartId, request.productId())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + request.quantity());
                    return existing;
                })
                .orElseGet(() -> new CartItem(cart, product, request.quantity()));

        return CartItemResponse.from(repository.save(item));
    }

    @Transactional(readOnly = true)
    public CartItemResponse get(Long cartId, Long itemId) {
        return CartItemResponse.from(findOrThrow(cartId, itemId));
    }

    @Transactional(readOnly = true)
    public List<CartItemResponse> list(Long cartId) {
        cartService.findOrThrow(cartId);
        return repository.findByCartId(cartId).stream().map(CartItemResponse::from).toList();
    }

    public CartItemResponse update(Long cartId, Long itemId, UpdateCartItemRequest request) {
        CartItem item = findOrThrow(cartId, itemId);
        item.setQuantity(request.quantity());
        return CartItemResponse.from(repository.save(item));
    }

    public void delete(Long cartId, Long itemId) {
        repository.delete(findOrThrow(cartId, itemId));
    }

    private CartItem findOrThrow(Long cartId, Long itemId) {
        cartService.findOrThrow(cartId);
        return repository.findByIdAndCartId(itemId, cartId)
                .orElseThrow(() -> new NotFoundException("CartItem", itemId));
    }
}
