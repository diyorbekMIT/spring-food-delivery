package com.epam.training.food;

import com.epam.training.food.data.DataStore;
import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Food;
import com.epam.training.food.domain.Order;
import com.epam.training.food.service.AuthenticationException;
import com.epam.training.food.service.FoodDeliveryService;
import com.epam.training.food.service.LowBalanceException;
import com.epam.training.food.values.FoodSelection;
import com.epam.training.food.view.View;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class Application {

    private final FoodDeliveryService service;
    private final DataStore dataStore;
    private final View view;

    public Application(FoodDeliveryService service, DataStore dataStore, View view) {
        this.service = service;
        this.dataStore = dataStore;
        this.view = view;
    }

    public void run() {
        dataStore.init();

        try {
            Customer customer = service.authenticate(view.readCredentials());
            view.printWelcomeMessage(customer);

            List<Food> foods = service.listAllFood();
            view.printAllFoods(foods);

            boolean done = false;
            while (!done) {
                try {
                    FoodSelection selection = view.readFoodSelection(foods);

                    if (selection == FoodSelection.NONE) {
                        Order order = service.createOrder(customer);
                        view.printOrderCreatedStatement(order, customer.getBalance());
                        dataStore.writeOrders();
                        done = true;
                    } else {
                        service.updateCart(customer, selection.food(), selection.amount());
                        view.printAddedToCart(selection.food(), selection.amount());
                    }
                } catch (LowBalanceException e) {
                    view.printErrorMessage(e.getMessage());
                } catch (IllegalStateException e) {
                    view.printErrorMessage(e.getMessage());
                    done = true;
                }
            }
        } catch (AuthenticationException e) {
            view.printErrorMessage(e.getMessage());
        }
    }
}