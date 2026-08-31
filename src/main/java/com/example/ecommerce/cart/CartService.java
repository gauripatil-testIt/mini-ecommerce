package com.example.ecommerce.cart;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.cart.CartDtos.CartResponse;
import com.example.ecommerce.cart.CartDtos.CreateCartRequest;
import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.customer.Customer;
import com.example.ecommerce.customer.CustomerService;

@Service
@Transactional
public class CartService {

    private final CartRepository repository;
    private final CustomerService customerService;

    public CartService(CartRepository repository, CustomerService customerService) {
        this.repository = repository;
        this.customerService = customerService;
    }

    public CartResponse create(CreateCartRequest request) {
        Customer customer = customerService.findOrThrow(request.customerId());
        Cart cart = new Cart(customer);
        return CartResponse.from(repository.save(cart));
    }

    @Transactional(readOnly = true)
    public CartResponse get(Long id) {
        return CartResponse.from(findOrThrow(id));
    }

    public Cart findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Cart", id));
    }
}
