import com.belkin.streamApi.model.Customer;
import com.belkin.streamApi.model.Order;
import com.belkin.streamApi.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    private static List<Customer> customers;
    private static Map<Long, Product> productMap;
    private static Map<Long, Order> orderMap;

    public static void main(String[] args) {
        init();
        fillOrders();
        fillCustomersOrder();

        //1. Получите список продуктов из категории "Books" с ценой более 100.
        List<Product> productsWhenPriceOver100 = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .flatMap(order -> order.getProducts().stream()
                                .filter(product -> product.getCategory().equalsIgnoreCase("Books"))
                                .filter(product -> product.getPrice().compareTo(new BigDecimal("100")) > 0)
                        )
                )
                .toList();
        System.out.println("Задача1");
        productsWhenPriceOver100.forEach(System.out::println);

        //2. Получите список заказов с продуктами из категории "Children's products".
        List<Order> productChildrensCategory = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .filter(order -> order.getProducts().stream()
                                .anyMatch(product -> product.getCategory().equalsIgnoreCase("childrens products"))
                        )

                )
                .toList();
        System.out.println("Задача2");
        productChildrensCategory.forEach(order -> System.out.println(order.getProducts()));

        //3. Получите список продуктов из категории "Toys" и примените скидку 10% и получите сумму всех продуктов.
        BigDecimal totalPrice = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .flatMap(order -> order.getProducts().stream()
                                .filter(product -> product.getCategory().equalsIgnoreCase("Toys"))))
                .map(product -> product.getPrice().multiply(new BigDecimal("0.9")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Задача3");
        System.out.println(totalPrice);


        //4. Получите список продуктов, заказанных клиентом второго уровня между 01-фев-2021 и 01-апр-2021.
        List<Product> productsByClient = customers.stream()
                .filter(customer -> customer.getLevel() == 2L)
                .flatMap(customer -> customer.getOrders().stream()
                        .filter(order -> order.getOrderDate().isAfter(LocalDate.of(2021, 1, 31))
                                && order.getOrderDate().isBefore(LocalDate.of(2021, 4, 2)))
                        .flatMap(order -> order.getProducts().stream()))
                .toList();

        //5. Получите топ 2 самые дешевые продукты из категории "Books".
        List<Product> minTopTwo = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .flatMap(order -> order.getProducts().stream()
                                .filter(product -> product.getCategory().equalsIgnoreCase("Books"))))
                .sorted(Comparator.comparing(Product::getPrice))
                .limit(2)
                .toList();
        System.out.println("Задача 5");
        System.out.println(minTopTwo);

        //6. Получите 3 самых последних сделанных заказа.
        List<Order> lastOrders = customers.stream()
                .flatMap(customer -> customer.getOrders().stream())
                .sorted(Comparator.comparing(Order::getOrderDate).reversed())
                .limit(3)
                .toList();
        System.out.println("Задача 6");
        System.out.println(lastOrders);

        //7. Получите список заказов, сделанных 15-марта-2021, выведите id заказов в консоль и затем верните список их продуктов.
        List<Long> ordersId = customers.stream()
                .flatMap(customer -> customer.getOrders().stream())
                .filter(order -> order.getOrderDate().equals(LocalDate.of(2021, 3, 15)))
                .map(Order::getId)
                .toList();
        System.out.println("Задача 7");
        ordersId.forEach(System.out::println);

        List<Product> productsOfId = ordersId.stream()
                .flatMap(id -> orderMap.get(id).getProducts().stream())
                .toList();
        productsOfId.forEach(System.out::println);

        // 8. Рассчитайте общую сумму всех заказов, сделанных в феврале 2021.
        BigDecimal sum = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .filter(order -> order.getOrderDate().isBefore(LocalDate.of(2021, 3, 1)) && order.getOrderDate().isAfter(LocalDate.of(2021, 1, 31))))
                .flatMap(order -> order.getProducts().stream())
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println(sum);

        // 9. Рассчитайте средний платеж по заказам, сделанным 14-марта-2021.
        List<Product> averagePaymentOfOrders = customers.stream()
                .flatMap(customer -> customer.getOrders().stream())
                .filter(order -> order.getOrderDate().isEqual(LocalDate.of(2021, 3, 14)))
                .flatMap(order -> order.getProducts().stream())
                .toList();
        BigDecimal averagePayment = averagePaymentOfOrders.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPayment = averagePayment.divide(new BigDecimal(averagePaymentOfOrders.size()), 2, RoundingMode.HALF_UP);

        //10. Получите набор статистических данных (сумма, среднее, максимум, минимум, количество) для всех продуктов категории "Книги".
        List<Product> books = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .flatMap(order -> order.getProducts().stream())
                        .filter(product -> product.getCategory().equalsIgnoreCase("Books")))
                .toList();
        BigDecimal sumOfBooks = books.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Задача 10");
        System.out.println("общая сумма: " + sumOfBooks);

        BigDecimal avargePrice = sumOfBooks.divide(new BigDecimal(books.size()), 2, RoundingMode.HALF_UP);
        System.out.println("Средняя сумма: " + avargePrice);

        Optional<BigDecimal> maxSum = books.stream()
                .map(Product::getPrice)
                .max(BigDecimal::compareTo);
        maxSum.ifPresent(bigDecimal -> System.out.println("Максимальная сумма: " + bigDecimal));

        Optional<BigDecimal> minSum = books.stream()
                .map(Product::getPrice)
                .min(BigDecimal::compareTo);
        minSum.ifPresent(bigDecimal -> System.out.println("Минимальная сумма: " + bigDecimal));

        int booksSize = books.size();
        System.out.println("общее количество: " + booksSize);

        //11. Получите данные Map<Long, Integer> → key - id заказа, value - кол-во товаров в заказе
        Map<Long, Integer> productsInOrder = customers.stream()
                .flatMap(customer -> customer.getOrders().stream())
                .collect(Collectors.toMap(Order::getId, order -> order.getProducts().size()));

        //12. Создайте Map<Customer, List<Order>> → key - покупатель, value - список его заказов
        Map<Customer, List<Order>> customerOrders = customers.stream()
                .collect(Collectors.toMap(customer -> customer, customer -> customer.getOrders().stream().toList()));

        //13. Создайте Map<Order, Double> → key - заказ, value - общая сумма продуктов заказа.
        Map<Order, Double> ordersProductSum = customers.stream()
                .flatMap(customer -> customer.getOrders().stream())
                .collect(Collectors.toMap(order -> order, order -> order.getProducts().stream()
                        .map(Product::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .doubleValue()));

        //14. Получите Map<String, List<String>> → key - категория, value - список названий товаров в категории
        Map<String, List<String>> productsInCategory = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .flatMap(order -> order.getProducts().stream()))
                .collect(Collectors.groupingBy(Product::getCategory,
                        Collectors.mapping(Product::getName, Collectors.toList())));

        //15. Получите Map<String, Product> → самый дорогой продукт по каждой категории.
        Map<String, Product> overPriceProduct = customers.stream()
                .flatMap(customer -> customer.getOrders().stream()
                        .flatMap(order -> order.getProducts().stream()))
                .collect(Collectors.groupingBy(Product::getCategory,
                        Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparing(Product::getPrice)), Optional::get)));
    }

    public static void init() {
        customers = new ArrayList<>();
        customers.add(new Customer(111L, "Bob", 1L, new HashSet<>()));
        customers.add(new Customer(123L, "Boby", 2L, new HashSet<>()));
        customers.add(new Customer(112L, "Bobak", 3L, new HashSet<>()));
        customers.add(new Customer(113L, "Bober", 4L, new HashSet<>()));
        customers.add(new Customer(114L, "Bobland", 5L, new HashSet<>()));

        productMap = new HashMap<>();
        productMap.put(123L, new Product(123L, "book", "Books", new BigDecimal("150.50")));
        productMap.put(124L, new Product(124L, "book2", "Books", new BigDecimal("89.50")));
        productMap.put(125L, new Product(125L, "book3", "Books", new BigDecimal("29.50")));

        productMap.put(222L, new Product(222L, "lego1", "toys", new BigDecimal("155.50")));
        productMap.put(223L, new Product(223L, "lego2", "toys", new BigDecimal("99.50")));
        productMap.put(224L, new Product(224L, "lego3", "toys", new BigDecimal("88.50")));

        productMap.put(333L, new Product(333L, "pampers1", "childrens products", new BigDecimal("150.50")));
        productMap.put(334L, new Product(334L, "pampers2", "childrens products", new BigDecimal("44.50")));
        productMap.put(335L, new Product(335L, "pampers3", "childrens products", new BigDecimal("55.50")));

        orderMap = new HashMap<>();
        orderMap.put(444L, new Order(444L, LocalDate.of(2021, 2, 1),
                LocalDate.of(2021, 2, 8), "Доставлен", new HashSet<>()));
        orderMap.put(445L, new Order(445L, LocalDate.of(2021, 3, 15),
                LocalDate.of(2021, 2, 9), "В пути", new HashSet<>()));
        orderMap.put(446L, new Order(446L, LocalDate.of(2021, 3, 15),
                LocalDate.of(2021, 2, 10), "На сборке", new HashSet<>()));
        orderMap.put(447L, new Order(447L, LocalDate.of(2021, 3, 14),
                LocalDate.of(2021, 2, 11), "Доставлен", new HashSet<>()));
        orderMap.put(448L, new Order(448L, LocalDate.of(2021, 3, 14),
                LocalDate.of(2021, 2, 12), "Задерживается", new HashSet<>()));
    }

    public static void fillOrders() {
        orderMap.values().forEach(order -> {
            List<Product> list = new ArrayList<>(productMap.values());
            Collections.shuffle(list);
            Set<Product> set = list.stream()
                    .limit(5)
                    .collect(Collectors.toSet());
            order.getProducts().addAll(set);
        });
    }

    public static void fillCustomersOrder() {
        customers.forEach(customer -> {
            List<Order> list = new ArrayList<>(orderMap.values());
            Collections.shuffle(list);
            Set<Order> set = list.stream()
                    .limit(5)
                    .collect(Collectors.toSet());
            customer.getOrders().addAll(set);
        });
    }
}