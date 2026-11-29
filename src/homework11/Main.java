package homework11;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String PRODUCTS_FILE = "products.txt";
    private static final String ORDERS_FILE = "orders.txt";
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Product> products = new ArrayList<>();
    private static final List<Order> orders = new ArrayList<>();

    public static void main(String[] args) {
        loadProducts();
        loadOrders();

        while (true) {
            System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
            System.out.println("1. Работа с товарами");
            System.out.println("2. Работа с заказами");
            System.out.println("0. Выход");

            int choice = readInt("Выберите пункт: ");

            switch (choice) {
                case 1:
                    productMenu();
                    break;
                case 2:
                    orderMenu();
                    break;
                case 0:
                    saveProducts();
                    saveOrders();
                    System.out.println("До свидания!");
                default:
                    System.out.println("Такого пункта нет.");
            }
        }
    }

    private static void productMenu() {
        while (true) {
            System.out.println("\n=== ТОВАРЫ ===");
            System.out.println("1. Показать все товары");
            System.out.println("2. Добавить товар");
            System.out.println("3. Удалить товар");
            System.out.println("0. Назад в главное меню");

            int choice = readInt("Выберите пункт: ");

            switch (choice) {
                case 1:
                    showProducts();
                    break;
                case 2:
                    addProduct();
                    break;
                case 3:
                    deleteProduct();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Такого пункта нет.");
            }
        }
    }

    private static void orderMenu() {
        while (true) {
            System.out.println("\n=== ЗАКАЗЫ ===");
            System.out.println("1. Показать все заказы");
            System.out.println("2. Добавить заказ");
            System.out.println("3. Удалить заказ");
            System.out.println("0. Назад в главное меню");

            int choice = readInt("Выберите пункт: ");

            switch (choice) {
                case 1:
                    showOrders();
                    break;
                case 2:
                    addOrder();
                    break;
                case 3:
                    deleteOrder();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Такого пункта нет.");
            }
        }
    }

    private static void showProducts() {
        if (products.isEmpty()) {
            System.out.println("Товаров пока нет.");
            return;
        }

        for (Product product : products) {
            System.out.println("ID: " + product.getId()
                    + ", Название: " + product.getName()
                    + ", Дата изготовления: " + DATE_FORMATTER.format(product.getManufactureDate()));
        }
    }

    private static void addProduct() {
        System.out.print("Введите название товара: ");
        String name = scanner.nextLine().trim();

        while (name.isEmpty()) {
            System.out.print("Название не может быть пустым. Повторите ввод: ");
            name = scanner.nextLine().trim();
        }

        LocalDate manufactureDate = readDate("Введите дату изготовления (дд.мм.гггг): ");
        int id = getNextProductId();

        products.add(new Product(id, name, manufactureDate));
        saveProducts();
        System.out.println("Товар добавлен. Его ID: " + id);
    }

    private static void deleteProduct() {
        int id = readInt("Введите ID товара для удаления: ");
        Product product = findProductById(id);

        if (product == null) {
            System.out.println("Товар с таким ID не найден.");
            return;
        }

        try {
            checkProductCanBeDeleted(product);
            products.remove(product);
            saveProducts();
            System.out.println("Товар удалён.");
        } catch (ProductInOrderException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void checkProductCanBeDeleted(Product product) throws ProductInOrderException {
        for (Order order : orders) {
            for (Product orderProduct : order.getProducts()) {
                if (orderProduct.getId() == product.getId()) {
                    throw new ProductInOrderException("Нельзя удалить товар: он находится в заказе с ID " + order.getId() + ".");
                }
            }
        }
    }

    private static void showOrders() {
        if (orders.isEmpty()) {
            System.out.println("Заказов пока нет.");
            return;
        }

        for (Order order : orders) {
            System.out.println("\nЗаказ ID: " + order.getId());
            System.out.println("Дата оформления: " + DATE_FORMATTER.format(order.getOrderDate()));
            System.out.println("Товары:");

            for (Product product : order.getProducts()) {
                System.out.println("  ID: " + product.getId() + ", Название: " + product.getName());
            }
        }
    }

    private static void addOrder() {
        if (products.isEmpty()) {
            System.out.println("Нельзя создать заказ: сначала добавьте товары.");
            return;
        }

        List<Product> selectedProducts = new ArrayList<>();

        while (true) {
            System.out.println("\nДоступные товары:");
            showProducts();
            int productId = readInt("Введите ID товара (0 - закончить): ");

            if (productId == 0) {
                break;
            }

            Product product = findProductById(productId);

            if (product == null) {
                System.out.println("Товар с таким ID не найден.");
            } else if (containsProduct(selectedProducts, productId)) {
                System.out.println("Этот товар уже добавлен в заказ.");
            } else {
                selectedProducts.add(product);
                System.out.println("Товар добавлен в заказ.");
            }
        }

        if (selectedProducts.isEmpty()) {
            System.out.println("Заказ не создан: нужно добавить хотя бы один товар.");
            return;
        }

        int id = getNextOrderId();
        Order order = new Order(id, selectedProducts, LocalDate.now());
        orders.add(order);
        saveOrders();
        System.out.println("Заказ создан. Его ID: " + id);
    }

    private static void deleteOrder() {
        int id = readInt("Введите ID заказа для удаления: ");
        Order order = findOrderById(id);

        if (order == null) {
            System.out.println("Заказ с таким ID не найден.");
            return;
        }

        orders.remove(order);
        saveOrders();
        System.out.println("Заказ удалён.");
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Введите число.");
            }
        }
    }

    private static LocalDate readDate(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Неверный формат даты. Используйте дд.мм.гггг.");
            }
        }
    }

    private static Product findProductById(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }

    private static Order findOrderById(int id) {
        for (Order order : orders) {
            if (order.getId() == id) {
                return order;
            }
        }
        return null;
    }

    private static boolean containsProduct(List<Product> list, int id) {
        for (Product product : list) {
            if (product.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private static int getNextProductId() {
        int maxId = 0;
        for (Product product : products) {
            if (product.getId() > maxId) {
                maxId = product.getId();
            }
        }
        return maxId + 1;
    }

    private static int getNextOrderId() {
        int maxId = 0;
        for (Order order : orders) {
            if (order.getId() > maxId) {
                maxId = order.getId();
            }
        }
        return maxId + 1;
    }

    private static void loadProducts() {
        try (BufferedReader reader = new BufferedReader(new FileReader(PRODUCTS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", 3);

                if (data.length != 3) {
                    continue;
                }

                try {
                    int id = Integer.parseInt(data[0]);
                    String name = data[1];
                    LocalDate date = LocalDate.parse(data[2]);
                    products.add(new Product(id, name, date));
                } catch (RuntimeException e) {
                    System.out.println("Не удалось прочитать товар из файла: " + line);
                }
            }
        } catch (IOException e) { }
    }

    private static void loadOrders() {
        try (BufferedReader reader = new BufferedReader(new FileReader(ORDERS_FILE))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", 3);

                if (data.length != 3) {
                    continue;
                }

                try {
                    int id = Integer.parseInt(data[0]);
                    LocalDate date = LocalDate.parse(data[1]);
                    List<Product> orderProducts = new ArrayList<>();

                    if (data[2].isEmpty()) {
                        String[] productIds = data[2].split(",");

                        for (String productId : productIds) {
                            Product product = findProductById(Integer.parseInt(productId));
                            if (product != null) {
                                orderProducts.add(product);
                            }
                        }
                    }

                    orders.add(new Order(id, orderProducts, date));
                } catch (RuntimeException e) {
                    System.out.println("Не удалось прочитать заказ из файла: " + line);
                }
            }
        } catch (IOException e) { }
    }

    private static void saveProducts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRODUCTS_FILE))) {
            for (Product product : products) {
                writer.write(product.getId() + "|" + product.getName() + "|" + product.getManufactureDate());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении товаров: " + e.getMessage());
        }
    }

    private static void saveOrders() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ORDERS_FILE))) {
            for (Order order : orders) {
                writer.write(order.getId() + "|" + order.getOrderDate() + "|");

                for (int i = 0; i < order.getProducts().size(); i++) {
                    if (i > 0) {
                        writer.write(",");
                    }
                    writer.write(String.valueOf(order.getProducts().get(i).getId()));
                }

                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении заказов: " + e.getMessage());
        }
    }
}
