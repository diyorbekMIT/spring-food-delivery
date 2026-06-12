package com.epam.training.food.data;

import com.epam.training.food.domain.Cart;
import com.epam.training.food.domain.Customer;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerReader extends Reader<Customer> {

    @Override
    public List<Customer> read(String path) {
        var lines = readFromFile(path);
        return lines
                .stream()
                .map(this::buildCustomer)
                .collect(Collectors.toList());
    }

    private Customer buildCustomer(String line) {
        var strings = splitLineByComma(line);
        var customerId = Long.parseLong(strings[2]);
        return new Customer.Builder()
            .userName(strings[0])
            .password(strings[1])
            .id(customerId)
            .name(strings[3])
            .balance(new BigDecimal(strings[4]))
            .cart(Cart.getEmptyCart())
            .build();
    }
}
