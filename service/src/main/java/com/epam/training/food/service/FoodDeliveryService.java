package com.epam.training.food.service;

import com.epam.training.food.domain.Credentials;
import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Food;
import com.epam.training.food.domain.Order;

import java.util.List;

public interface FoodDeliveryService {
    Customer authenticate(Credentials credentials) throws AuthenticationException;

    List<Food> listAllFood();

    Order createOrder(Customer customer) throws IllegalStateException;

    void updateCart(Customer customer, Food food, int amount) throws LowBalanceException, IllegalArgumentException;
}

