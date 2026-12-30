package org.yearup.service;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;


    public OrderService(OrderRepository orderRepository, OrderLineItemRepository orderLineItemRepository, ShoppingCartService shoppingCartService, ProfileService profileService) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }
    @Transactional
    public Order checkout(int userId){
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        if(cart.getItems().isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Shopping cart is empty!");

        }
        Order order = createOrder(userId);

        for (ShoppingCartItem item: cart.getItems().values()) {
            order.getLines().add(createLine(order.getOrder_id(),item));
        }

        order.setTotal(cart.getTotal());
        shoppingCartService.clearCart(userId);

        return order;

    }
    private Order createOrder(int userId){
        Profile profile = profileService.getByUserId(userId);

        Order order = new Order();

        order.setUser_id(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());


        return orderRepository.save(order);
    }
    private OrderLineItem createLine(int orderId,ShoppingCartItem item) {

        BigDecimal price = item.getProduct().getPrice();
        BigDecimal fullPrice = price.multiply(BigDecimal.valueOf(item.getQuantity()));
        BigDecimal discount = fullPrice.subtract(item.getLineTotal());

        OrderLineItem line = new OrderLineItem(orderId, item.getProduct().getProductId()
                ,price,item.getQuantity(),discount);
        return orderLineItemRepository.save(line);

    }
}
