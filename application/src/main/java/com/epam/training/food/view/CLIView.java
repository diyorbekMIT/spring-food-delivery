package com.epam.training.food.view;

import com.epam.training.food.domain.*;
import com.epam.training.food.values.FoodSelection;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

@Component
public class CLIView implements View {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public Credentials readCredentials() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();
        return new Credentials(username, password);
    }

    @Override
    public void printWelcomeMessage(Customer customer) {
        System.out.println("Welcome, " + customer.getName() + "!");
        System.out.println("Your balance: " + customer.getBalance());
    }

    @Override
    public void printAllFoods(List<Food> foods) {
        System.out.println("Available foods:");
        for (int i = 0; i < foods.size(); i++) {
            Food f = foods.get(i);
            System.out.println((i + 1) + ". " + f.getName() + " - " + f.getPrice());
        }
    }

    @Override
    public FoodSelection readFoodSelection(List<Food> foods) {
        System.out.print("Enter food number and amount (e.g. '1 2'), or press Enter to order: ");
        String line = scanner.nextLine().trim();

        if (line.isEmpty()) {
            return FoodSelection.NONE;
        }

        String[] parts = line.split("\\s+");
        int index = Integer.parseInt(parts[0]) - 1;
        int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;

        return new FoodSelection(foods.get(index), amount);
    }

    @Override
    public void printAddedToCart(Food food, int amount) {
        System.out.println(amount + "x " + food.getName() + " added to cart.");
    }

    @Override
    public void printOrderCreatedStatement(Order order, BigDecimal balance) {
        System.out.println("Order created!");
        for (OrderItem item : order.getOrderItems()) {
            System.out.println(" - " + item.getPieces() + "x " + item.getFood().getName()
                    + " : " + item.getPrice());
        }
        System.out.println("Total: " + order.getPrice());
        System.out.println("Remaining balance: " + balance);
    }

    @Override
    public void printErrorMessage(String message) {
        System.out.println("Error: " + message);
    }
}