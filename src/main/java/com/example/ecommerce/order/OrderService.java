package com.example.ecommerce.order;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.order.OrderDtos.CreateOrderRequest;
import com.example.ecommerce.order.OrderDtos.OrderResponse;
import com.example.ecommerce.order.OrderDtos.UpdateOrderRequest;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;

@Service
@Transactional
public class OrderService {

    private final OrderRepository repository;
    private final ProductService productService;

    public OrderService(OrderRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    public OrderResponse create(CreateOrderRequest request) {
        Product product = productService.findOrThrow(request.productId());
        Order order = new Order(
                request.customerName(), product, request.quantity(), product.getPrice(), request.status());
        return OrderResponse.from(repository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return OrderResponse.from(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> list() {
        return repository.findAll().stream().map(OrderResponse::from).toList();
    }

    public OrderResponse update(Long id, UpdateOrderRequest request) {
        Order order = findOrThrow(id);
        Product product = productService.findOrThrow(request.productId());
        order.setCustomerName(request.customerName());
        order.setProduct(product);
        order.setQuantity(request.quantity());
        order.setUnitPrice(product.getPrice());
        order.setStatus(request.status());
        return OrderResponse.from(repository.save(order));
    }

    public void delete(Long id) {
        repository.delete(findOrThrow(id));
    }

    private Order findOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Order", id));
    }
}
