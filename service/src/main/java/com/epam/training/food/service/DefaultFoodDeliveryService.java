package com.epam.training.food.service;

import com.epam.training.food.data.DataStore;
import com.epam.training.food.domain.*;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class DefaultFoodDeliveryService implements FoodDeliveryService {
    private final DataStore dataStore;

    public DefaultFoodDeliveryService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    @Override
    public Customer authenticate(Credentials credentials) throws AuthenticationException {
        List<Customer> customers = dataStore.getCustomers();
        
        Optional<Customer> foundCustomer = customers.stream()
                .filter(c -> c.getUserName().equals(credentials.getUserName()) 
                        && c.getPassword().equals(credentials.getPassword()))
                .findFirst();

        if (foundCustomer.isPresent()) {
            return foundCustomer.get();
        } else {
            throw new AuthenticationException("Invalid credentials");
        }
    }

    @Override
    public List<Food> listAllFood() {
        return dataStore.getFoods();
    }

    @Override
    public Order createOrder(Customer customer) throws IllegalStateException {
        Cart cart = customer.getCart();
        
        if (cart.getOrderItems().isEmpty()) {
            throw new IllegalStateException("Cart is empty. Cannot create an order.");
        }

        BigDecimal cartPrice = cart.getPrice();
        BigDecimal currentBalance = customer.getBalance();

        if (cartPrice.compareTo(currentBalance) > 0) {
            throw new LowBalanceException("Insufficient balance to create order");
        }

        Order order = new Order();
        order.setCustomerId(customer.getId());
        order.setPrice(cartPrice);
        order.setTimestampCreated(LocalDateTime.now());
        order.setOrderItems(new ArrayList<>(cart.getOrderItems()));

        if (dataStore.getCustomers().stream().noneMatch(existing -> existing.getId() == customer.getId())) {
            dataStore.getCustomers().add(customer);
        }

        Order savedOrder = dataStore.createOrder(order);

        if (customer.getOrders().stream().noneMatch(existing -> Objects.equals(existing.getOrderId(), savedOrder.getOrderId()))) {
            customer.getOrders().add(savedOrder);
        }

        if (dataStore.getOrders().stream().noneMatch(existing -> Objects.equals(existing.getOrderId(), savedOrder.getOrderId()))) {
            dataStore.getOrders().add(savedOrder);
        }

        // Deduct from balance and clear cart
        customer.setBalance(currentBalance.subtract(cartPrice));
        cart.setOrderItems(new ArrayList<>());
        cart.setPrice(BigDecimal.ZERO);

        return savedOrder;
    }

    @Override
    public void updateCart(Customer customer, Food food, int amount) throws LowBalanceException, IllegalArgumentException {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        Cart cart = customer.getCart();
        Optional<OrderItem> existingItem = cart.getOrderItems().stream()
                .filter(item -> item.getFood().equals(food))
                .findFirst();

        if (amount == 0) {
            if (existingItem.isEmpty()) {
                throw new IllegalArgumentException("Item not found in cart");
            }
            // Remove item
            OrderItem item = existingItem.get();
            cart.getOrderItems().remove(item);
            cart.setPrice(cart.getPrice().subtract(item.getPrice()));
        } else {
            BigDecimal itemPrice = food.getPrice().multiply(BigDecimal.valueOf(amount));
            
            if (existingItem.isPresent()) {
                // Update existing item
                OrderItem item = existingItem.get();
                BigDecimal priceDifference = itemPrice.subtract(item.getPrice());
                BigDecimal newCartPrice = cart.getPrice().add(priceDifference);
                
                if (newCartPrice.compareTo(customer.getBalance()) > 0) {
                    throw new LowBalanceException("Insufficient balance to update cart");
                }
                
                item.setPieces(amount);
                item.setPrice(itemPrice);
                cart.setPrice(newCartPrice);
            } else {
                // Add new item
                BigDecimal newCartPrice = cart.getPrice().add(itemPrice);
                
                if (newCartPrice.compareTo(customer.getBalance()) > 0) {
                    throw new LowBalanceException("Insufficient balance to add item to cart");
                }
                
                OrderItem newItem = new OrderItem();
                newItem.setFood(food);
                newItem.setPieces(amount);
                newItem.setPrice(itemPrice);
                
                cart.getOrderItems().add(newItem);
                cart.setPrice(newCartPrice);
            }
        }
    }
}




