package com.example.ecommerce.order;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.common.NotFoundException;
import com.example.ecommerce.customer.Customer;
import com.example.ecommerce.customer.CustomerService;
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
    private final CustomerService customerService;

    public OrderService(OrderRepository repository, ProductService productService, CustomerService customerService) {
        this.repository = repository;
        this.productService = productService;
        this.customerService = customerService;
    }

    public OrderResponse create(CreateOrderRequest request) {
        Product product = productService.findOrThrow(request.productId());
        Customer customer = customerService.findOrThrow(request.customerId());
        Order order = new Order(
                customer, product, request.quantity(), product.getPrice(), request.status());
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
        Customer customer = customerService.findOrThrow(request.customerId());

        order.setCustomer(customer);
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
