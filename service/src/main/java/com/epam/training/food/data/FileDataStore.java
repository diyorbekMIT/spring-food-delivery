package com.epam.training.food.data;

import com.epam.training.food.domain.Customer;
import com.epam.training.food.domain.Food;
import com.epam.training.food.domain.Order;
import com.epam.training.food.domain.OrderItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
public class FileDataStore implements DataStore {

    private static final String CUSTOMERS_FILE = "customers.csv";
    private static final String FOODS_FILE = "foods.csv";
    private static final String ORDERS_FILE = "orders.csv";
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int ORDER_CSV_COLUMN_COUNT = 7;

    private final String baseDirPath;

    private final List<Customer> customers = new ArrayList<>();
    private final List<Food> foods = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();

    private final CustomerReader customerReader = new CustomerReader();
    private final FoodReader foodReader = new FoodReader();
    private final OrderWriter orderWriter = new OrderWriter();

    public FileDataStore(@Value("${baseDirPath}") String baseDirPath) {
        this.baseDirPath = baseDirPath;
    }

    public void init() {
        loadCustomers();
        loadFoods();
        loadOrders();
    }

    @Override
    public List<Customer> getCustomers() {
        return customers;
    }

    @Override
    public List<Food> getFoods() {
        return foods;
    }

    @Override
    public List<Order> getOrders() {
        return orders;
    }

    @Override
    public Order createOrder(Order order) {
        order.setOrderId(getNextOrderId());
        orders.add(order);
        attachOrderToOwner(order);
        return order;
    }

    @Override
    public void writeOrders() {
        String path = resolvePath(ORDERS_FILE);
        orderWriter.writeOrders(orders, path);
    }

    // --------- private helpers ---------

    private void loadCustomers() {
        String path = resolvePath(CUSTOMERS_FILE);
        customers.clear();
        customers.addAll(customerReader.read(path));
    }

    private void loadFoods() {
        String path = resolvePath(FOODS_FILE);
        foods.clear();
        foods.addAll(foodReader.read(path));
    }

    private void loadOrders() {
        Path path = Paths.get(resolvePath(ORDERS_FILE)).normalize().toAbsolutePath();
        logOrdersFileState(path);

        orders.clear();

        if (!Files.exists(path)) {
            ensureEmptyOrdersFileExists(path);
            return;
        }

        List<String> lines = readOrdersFile(path);
        if (lines.isEmpty()) {
            return;
        }

        Map<Long, OrderBuilderHelper> ordersById = parseOrderLines(lines);
        buildAndRegisterOrders(ordersById);
    }

    private void logOrdersFileState(Path path) {
        try {
            long lineCount = Files.exists(path) ? Files.readAllLines(path).size() : 0;
            System.out.println("[FileDataStore] orders file: " + path
                    + ", exists=" + Files.exists(path) + ", lines=" + lineCount);
        } catch (IOException ignored) {
            // best-effort logging only
        }
    }

    private void ensureEmptyOrdersFileExists(Path path) {
        try {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            Files.write(path, new byte[0]);
        } catch (IOException e) {
            throw new RuntimeException("IOException happened while preparing file: " + path, e);
        }
    }

    private List<String> readOrdersFile(Path path) {
        try {
            return Files.readAllLines(path);
        } catch (IOException e) {
            throw new RuntimeException("IOException happened while reading file: " + path, e);
        }
    }

    private Map<Long, OrderBuilderHelper> parseOrderLines(List<String> lines) {
        Map<Long, OrderBuilderHelper> map = new LinkedHashMap<>();

        for (String line : lines) {
            if (line == null || line.isBlank()) {
                continue;
            }
            parseOrderLine(line, map);
        }

        return map;
    }

    private void parseOrderLine(String line, Map<Long, OrderBuilderHelper> map) {
        String[] parts = line.split(",");
        if (parts.length != ORDER_CSV_COLUMN_COUNT) {
            throw new IllegalArgumentException("Invalid orders.csv line: " + line);
        }

        Long orderId = Long.parseLong(parts[0].trim());
        long customerId = Long.parseLong(parts[1].trim());
        String foodName = parts[2].trim();
        int pieces = Integer.parseInt(parts[3].trim());
        BigDecimal itemPrice = new BigDecimal(parts[4].trim());
        LocalDateTime timestamp = LocalDateTime.parse(parts[5].trim(), DATE_TIME_FORMATTER);
        BigDecimal totalPrice = new BigDecimal(parts[6].trim());

        Food food = findFoodByName(foodName);
        if (food == null) {
            throw new IllegalStateException("Food not found: " + foodName);
        }

        OrderItem item = new OrderItem(food, pieces, itemPrice);

        OrderBuilderHelper helper = map.computeIfAbsent(orderId,
                id -> new OrderBuilderHelper(id, customerId, timestamp, totalPrice));
        helper.items.add(item);
    }

    private void buildAndRegisterOrders(Map<Long, OrderBuilderHelper> ordersById) {
        for (OrderBuilderHelper helper : ordersById.values()) {
            Order order = new Order(
                    helper.orderId,
                    helper.customerId,
                    helper.items,
                    helper.totalPrice,
                    helper.timestamp
            );
            orders.add(order);
            attachOrderToOwner(order);
        }
    }

    private void attachOrderToOwner(Order order) {
        Customer owner = findCustomerById(order.getCustomerId());
        if (owner != null && !owner.getOrders().contains(order)) {
            owner.getOrders().add(order);
        }
    }

    private String resolvePath(String fileName) {
        return Paths.get(baseDirPath, fileName)
                .normalize()
                .toAbsolutePath()
                .toString();
    }

    private long getNextOrderId() {
        return orders.stream()
                .map(Order::getOrderId)
                .filter(Objects::nonNull)
                .max(Long::compareTo)
                .orElse(-1L) + 1L;  // first id = 0
    }

    private Customer findCustomerById(long id) {
        for (Customer c : customers) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private Food findFoodByName(String name) {
        for (Food f : foods) {
            if (f.getName().equals(name)) {
                return f;
            }
        }
        return null;
    }

    private static class OrderBuilderHelper {
        final Long orderId;
        final long customerId;
        final LocalDateTime timestamp;
        final BigDecimal totalPrice;
        final List<OrderItem> items = new ArrayList<>();

        OrderBuilderHelper(Long orderId,
                           long customerId,
                           LocalDateTime timestamp,
                           BigDecimal totalPrice) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.timestamp = timestamp;
            this.totalPrice = totalPrice;
        }
    }
}