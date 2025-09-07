package com.ex;

import com.ex.entity.Client;
import com.ex.entity.Coupon;
import com.ex.entity.Order;
import com.ex.entity.Profile;
import com.ex.service.ClientService;
import com.ex.service.CouponService;
import com.ex.service.OrderService;
import com.ex.service.ProfileService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static ClientService clientService;
    private static ProfileService profileService;
    private static OrderService orderService;
    private static CouponService couponService;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext("com.ex");

        // Получаем сервисы
        clientService = context.getBean(ClientService.class);
        profileService = context.getBean(ProfileService.class);
        orderService = context.getBean(OrderService.class);
        couponService = context.getBean(CouponService.class);

        try {
            // Создаем тестовые данные
            createTestData();

            // Запускаем консольное меню
            runConsoleApp();

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
            context.close();
        }
    }

    private static void runConsoleApp() {
        while (true) {
            showMainMenu();
            int choice = getIntInput();

            switch (choice) {
                case 1 -> addClient();
                case 2 -> deleteClient();
                case 3 -> editProfile();
                case 4 -> addOrder();
                case 5 -> editCoupon();
                case 6 -> findOrders();
                case 7 -> showAllData();
                case 8 -> {
                    System.out.println("До свидания!");
                    return;
                }
                default -> System.out.println("Неверный выбор! Попробуйте снова.");
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("        СИСТЕМА УПРАВЛЕНИЯ КЛИЕНТАМИ");
        System.out.println("=".repeat(40));
        System.out.println("Выберите действие:");
        System.out.println("1. Добавить клиента");
        System.out.println("2. Удалить клиента");
        System.out.println("3. Редактировать профиль");
        System.out.println("4. Добавить заказ");
        System.out.println("5. Редактировать купоны");
        System.out.println("6. Найти заказы");
        System.out.println("7. Показать все данные");
        System.out.println("8. Выход");
        System.out.print("Введите номер команды: ");
    }

    private static void addClient() {
        System.out.println("\n=== Добавление клиента ===");

        System.out.print("Введите имя: ");
        String name = scanner.nextLine();

        System.out.print("Введите email: ");
        String email = scanner.nextLine();

        // Создаем клиента
        Client client = new Client(name, email);
        client = clientService.saveClient(client);
        System.out.println("Клиент создан с ID: " + client.getId());

        // Создаем профиль
        System.out.print("Введите адрес: ");
        String address = scanner.nextLine();

        System.out.print("Введите телефон: ");
        String phone = scanner.nextLine();

        Profile profile = new Profile(address, phone, client);
        profileService.saveProfile(profile);
        System.out.println("Профиль создан!");

        // Добавляем купоны
        List<Coupon> allCoupons = showAllCoupons();
        System.out.print("Введите ID купонов через запятую (или Enter для пропуска): ");
        String idsLine = scanner.nextLine().trim();

        if (!idsLine.isEmpty()) {
            List<Long> couponIds = Arrays.stream(idsLine.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();

            List<Coupon> selected = allCoupons.stream()
                    .filter(c -> couponIds.contains(c.getId()))
                    .toList();

            clientService.assignCoupons(client, selected);
            System.out.println("Купоны привязаны!");
        }

        // Добавляем начальный заказ (опционально)
        System.out.print("Хотите добавить начальный заказ? (y/n): ");
        if (scanner.nextLine().toLowerCase().startsWith("y")) {
            addOrderForClient(client);
        }

        System.out.println("Клиент успешно добавлен!");
    }

    private static void deleteClient() {
        System.out.println("\n=== Удаление клиента ===");
        showAllClients();

        System.out.print("Введите ID клиента для удаления: ");
        Long id = getLongInput();

        clientService.deleteClient(id);
        System.out.println("Клиент удален!");
    }

    private static void editProfile() {
        System.out.println("\n=== Редактирование профиля ===");
        showAllClients();

        System.out.print("Введите ID клиента: ");
        Long clientId = getLongInput();

        List<Profile> profiles = profileService.findAll();
        Profile profile = profiles.stream()
                .filter(p -> p.getClient().getId().equals(clientId))
                .findFirst()
                .orElse(null);

        if (profile == null) {
            System.out.println("Профиль не найден!");
            return;
        }

        System.out.println("Текущий адрес: " + profile.getAddress());
        System.out.print("Введите новый адрес (или Enter для пропуска): ");
        String newAddress = scanner.nextLine();
        if (!newAddress.isEmpty()) {
            profile.setAddress(newAddress);
        }

        System.out.println("Текущий телефон: " + profile.getPhone());
        System.out.print("Введите новый телефон (или Enter для пропуска): ");
        String newPhone = scanner.nextLine();
        if (!newPhone.isEmpty()) {
            profile.setPhone(newPhone);
        }

        profileService.updateProfile(profile);
        System.out.println("Профиль обновлен!");
    }

    private static void addOrder() {
        System.out.println("\n=== Добавление заказа ===");
        showAllClients();

        System.out.print("Введите ID клиента: ");
        Long clientId = getLongInput();

        List<Client> clients = clientService.findAll();
        Client client = clients.stream()
                .filter(c -> c.getId().equals(clientId))
                .findFirst()
                .orElse(null);

        if (client == null) {
            System.out.println("Клиент не найден!");
            return;
        }

        addOrderForClient(client);
    }

    private static void addOrderForClient(Client client) {
        System.out.print("Введите сумму заказа: ");
        BigDecimal amount = getBigDecimalInput();

        System.out.print("Введите статус (PENDING/COMPLETED/SHIPPED): ");
        String status = scanner.nextLine();

        Order order = new Order(amount, status, client);
        orderService.saveOrder(order);
        System.out.println("Заказ создан с ID: " + order.getId());
    }

    private static void editCoupon() {
        System.out.println("\n=== Редактирование купона ===");
        showAllCoupons();

        System.out.print("Введите ID купона: ");
        Long couponId = getLongInput();

        List<Coupon> coupons = couponService.findAll();
        Coupon coupon = coupons.stream()
                .filter(c -> c.getId().equals(couponId))
                .findFirst()
                .orElse(null);

        if (coupon == null) {
            System.out.println("Купон не найден!");
            return;
        }

        System.out.println("Текущий код: " + coupon.getCode());
        System.out.print("Введите новый код (или Enter для пропуска): ");
        String newCode = scanner.nextLine();
        if (!newCode.isEmpty()) {
            coupon.setCode(newCode);
        }

        System.out.println("Текущая скидка: " + coupon.getDiscount() + "%");
        System.out.print("Введите новую скидку (или Enter для пропуска): ");
        String discountStr = scanner.nextLine();
        if (!discountStr.isEmpty()) {
            coupon.setDiscount(Integer.parseInt(discountStr));
        }

        couponService.updateCoupon(coupon);
        System.out.println("Купон обновлен!");
    }

    private static void findOrders() {
        System.out.println("\n=== Поиск заказов ===");
        System.out.println("1. Показать все заказы");
        System.out.println("2. Поиск по статусу");
        System.out.print("Выберите вариант: ");

        int choice = getIntInput();
        List<Order> orders;

        switch (choice) {
            case 1 -> {
                orders = orderService.findAll();
                showOrders(orders);
            }
            case 2 -> {
                System.out.print("Введите статус: ");
                String status = scanner.nextLine();
                orders = orderService.findByStatus(status);
                showOrders(orders);
            }
            default -> System.out.println("Неверный выбор!");
        }
    }

    private static void showAllData() {
        System.out.println("\n=== Все данные системы ===");
        showAllClients();
        showAllCoupons();
        showOrders(orderService.findAll());
    }

    private static void showAllClients() {
        System.out.println("\n--- Клиенты ---");
        List<Client> clients = clientService.findAll();
        for (Client client : clients) {
            System.out.printf("ID: %d, Имя: %s, Email: %s, Дата регистрации: %s%n",
                    client.getId(), client.getName(), client.getEmail(), client.getRegistrationDate());
        }
    }

    private static List<Coupon> showAllCoupons() {
        System.out.println("\n--- Купоны ---");
        List<Coupon> coupons = couponService.findAll();
        for (Coupon coupon : coupons) {
            System.out.printf("ID: %d, Код: %s, Скидка: %d%%%n",
                    coupon.getId(), coupon.getCode(), coupon.getDiscount());
        }
        return coupons;
    }

    private static void showOrders(List<Order> orders) {
        System.out.println("\n--- Заказы ---");
        for (Order order : orders) {
            System.out.printf("ID: %d, Дата: %s, Сумма: %s, Статус: %s, Клиент: %s%n",
                    order.getId(), order.getOrderDate(), order.getTotalAmount(),
                    order.getStatus(), order.getClient().getName());
        }
        System.out.println("Найдено заказов: " + orders.size());
    }

    private static void createTestData() {
        // Создаем тестовые купоны
        Coupon coupon1 = new Coupon("DISCOUNT10", 10);
        Coupon coupon2 = new Coupon("SAVE20", 20);
        couponService.saveCoupon(coupon1);
        couponService.saveCoupon(coupon2);
        System.out.println("Тестовые данные созданы!");
    }

    private static int getIntInput() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Неверный формат! Введите число: ");
            }
        }
    }

    private static Long getLongInput() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return Long.parseLong(input);
            } catch (NumberFormatException e) {
                System.out.print("Неверный формат! Введите число: ");
            }
        }
    }

    private static BigDecimal getBigDecimalInput() {
        while (true) {
            try {
                String input = scanner.nextLine();
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.print("Неверный формат! Введите число: ");
            }
        }
    }
}