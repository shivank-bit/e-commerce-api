package com.main.Ecomm.service;

import com.main.Ecomm.dto.OrderDTO;
import com.main.Ecomm.dto.OrderItemDTO;
import com.main.Ecomm.model.OrderItem;
import com.main.Ecomm.model.Order;
import com.main.Ecomm.model.Product;
import com.main.Ecomm.model.User;
import com.main.Ecomm.repo.OrderRepository;
import com.main.Ecomm.repo.ProductRepository;
import com.main.Ecomm.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

//key - product id
//value - quantity
@Service
public class OrderService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    public OrderDTO placeOrder(Long userId, Map<Long, Integer> productQuantities, double totalAmount) {
        User user;
        try {
            user = userRepository.findById(userId).get();
        } catch (NoSuchElementException e) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(new Date());
        order.setStatus("Pending");
        order.setTotalAmount(totalAmount);

        List<OrderItem> orderItems = new ArrayList<>();
        List<OrderItemDTO> orderItemDTOS = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product;
            try {
                product = productRepository.findById(entry.getKey()).get();
            } catch (NoSuchElementException e) {
                throw new RuntimeException("Product Not found with id: " + entry.getKey());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(entry.getValue());
            orderItems.add(orderItem);

            orderItemDTOS.add(new OrderItemDTO(product.getName(), product.getPrice(), entry.getValue()));
        }

        order.setOrderItems(orderItems);
        Order savedOrder = orderRepository.save(order);
        return new OrderDTO(savedOrder.getId(), savedOrder.getTotalAmount(),
                savedOrder.getStatus(), savedOrder.getOrderDate(), orderItemDTOS);
    }

    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAllOrdersWithUsers();
        List<OrderDTO> orderDTOs = new ArrayList<>();
        for (Order order : orders) {
            orderDTOs.add(convertToDTO(order));
        }
        return orderDTOs;
    }

    private OrderDTO convertToDTO(Order order) {
        List<OrderItemDTO> orderItemDTOs = new ArrayList<>();
        for (OrderItem item : order.getOrderItems()) {
            orderItemDTOs.add(new OrderItemDTO(
                    item.getProduct().getName(),
                    item.getProduct().getPrice(),
                    item.getQuantity()
            ));
        }
// Get the user from the order first
        User user = order.getUser();

// Set default values
        String userName = "Unknown";
        String userEmail = "Unknown";

// If the user exists, update the name and email
        if (user != null) {
            userName = user.getName();
            userEmail = user.getEmail();
        }

// Now, creating the OrderDTO is much cleaner and easier to read
        return new OrderDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderDate(),
                userName,
                userEmail,
                orderItemDTOs
        );
    }

    public List<OrderDTO> getOrderByUser(Long userId) {
        User user;
        try {
            user = userRepository.findById(userId).get();
        } catch (NoSuchElementException e) {
            throw new RuntimeException("User not found with id: " + userId);
        }

        List<Order> orderList = orderRepository.findByUser(user);

        List<OrderDTO> orderDTOs = new ArrayList<>();
        for (Order order : orderList) {
            orderDTOs.add(convertToDTO(order));
        }
        return orderDTOs;
    }
}


