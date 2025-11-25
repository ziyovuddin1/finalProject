package uz.pdp.springbootecommerce.utils;

import lombok.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.entities.*;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.*;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;

import java.util.Arrays;

@Component
@Profile({"prod","dev"})
public class ApplicationInitializer implements ApplicationListener<ApplicationReadyEvent> {

    private final CustomerService customerService;
    private final UserRepo userRepo;
    private final CustomerRepo customerRepo;
    private final ShoppingCartRepo shoppingCartRepo;
    private final CategoryRepo categoryRepo;
    private final ProductRepo productRepo;
    private final AddressRepo addressRepo;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public ApplicationInitializer(
            CustomerService customerService,
            UserRepo userRepo,
            CustomerRepo customerRepo,
            ShoppingCartRepo shoppingCartRepo,
            CategoryRepo categoryRepo,
            ProductRepo productRepo,
            AddressRepo addressRepo,
            PasswordEncoder passwordEncoder,
            @Value("${admin.password}") String adminPassword
    ) {
        this.customerService = customerService;
        this.userRepo = userRepo;
        this.customerRepo = customerRepo;
        this.shoppingCartRepo = shoppingCartRepo;
        this.categoryRepo = categoryRepo;
        this.productRepo = productRepo;
        this.addressRepo = addressRepo;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void onApplicationEvent(@NonNull ApplicationReadyEvent event) {
        insertAdminUser();
        insertInitialData();
    }

    private void insertAdminUser() {
        String adminEmail = "admin@gmail.com";

        boolean exists = customerRepo.existsByEmail(adminEmail);
        if (exists) {
            System.out.println("Admin already exists. Skipping creation.");
            return;
        }

        NewCustomerDto adminUser = NewCustomerDto.builder()
                .email(adminEmail)
                .firstName("Admin")
                .lastName("User")
                .phoneNumber("1234567890")
                .password(adminPassword)
                .role(AppConstant.Role.ADMIN)
                .build();

        customerService.createCustomer(adminUser);
        System.out.println("Admin user created successfully.");
    }


    @Transactional
    public void insertInitialData() {
        // ===== USERS =====
        if (userRepo.count() == 1) { // faqat admin saqlangani uchun
            User user1 = User.builder()
                    .email("user1@gmail.com")
                    .password(passwordEncoder.encode("user1"))
                    .role(AppConstant.Role.USER)
                    .build();
            userRepo.save(user1);

            User user2 = User.builder()
                    .email("user2@gmail.com")
                    .password(passwordEncoder.encode("user2"))
                    .role(AppConstant.Role.USER)
                    .build();
            userRepo.save(user2);

            System.out.println("Sample users created");
        }

        // ===== CUSTOMERS & SHOPPING CARTS =====
        if (customerRepo.count() == 1) { // faqat admin saqlangani uchun
            User dbUser1 = userRepo.findByEmailIgnoreCase("user1@gmail.com").get();
            User dbUser2 = userRepo.findByEmailIgnoreCase("user2@gmail.com").get();

            Customer c1 = Customer.builder()
                    .firstName("user1")
                    .lastName("User1")
                    .email(dbUser1.getEmail())
                    .phoneNumber("1234567890")
                    .user(dbUser1)
                    .build();

            Customer c2 = Customer.builder()
                    .firstName("user2")
                    .lastName("User2")
                    .email(dbUser2.getEmail())
                    .phoneNumber("0987654321")
                    .user(dbUser2)
                    .build();

            customerRepo.saveAll(Arrays.asList(c1, c2));

            ShoppingCart cart1 = ShoppingCart.builder().customer(c1).total(10000).discount(0).build();
            ShoppingCart cart2 = ShoppingCart.builder().customer(c2).total(1000).discount(0).build();
            shoppingCartRepo.saveAll(Arrays.asList(cart1, cart2));

            c1.setShoppingCart(cart1);
            c2.setShoppingCart(cart2);
            customerRepo.saveAll(Arrays.asList(c1, c2));

            System.out.println("Sample customers and carts created");
        }

        // ===== CATEGORIES =====
        if (categoryRepo.count() == 0) {
            Category cat1 = Category.builder().name("Electronics").active(true).build();
            Category cat2 = Category.builder().name("Clothing").active(true).build();
            Category cat3 = Category.builder().name("Books").active(true).build();
            Category cat4 = Category.builder().name("Toys").active(true).build();
            Category cat5 = Category.builder().name("Home").active(true).build();
            categoryRepo.saveAll(Arrays.asList(cat1, cat2, cat3, cat4, cat5));
            System.out.println("Sample categories created");
        }

        // ===== PRODUCTS =====
        if (productRepo.count() == 0) {
            Category electronics = categoryRepo.findById(1L).get();
            Category clothing = categoryRepo.findById(2L).get();
            Category books = categoryRepo.findById(3L).get();

            Product p1 = Product.builder()
                    .name("Smartphone").desc("Latest smartphone").price(699.99)
                    .image("phone.jpg").sku("ELE-SMRT-001").category(electronics).createdBy(1L).build();
            Product p2 = Product.builder()
                    .name("Laptop").desc("High performance laptop").price(1299.99)
                    .image("laptop.jpg").sku("ELE-LAPT-002").category(electronics).createdBy(1L).build();
            Product p3 = Product.builder()
                    .name("T-Shirt").desc("Comfortable t-shirt").price(19.99)
                    .image("tshirt.jpg").sku("CLO-TSHI-003").category(clothing).createdBy(2L).build();
            Product p4 = Product.builder()
                    .name("Jeans").desc("Stylish jeans").price(49.99)
                    .image("jeans.jpg").sku("CLO-JEAN-004").category(clothing).createdBy(2L).build();
            Product p5 = Product.builder()
                    .name("Java Book").desc("Learn Java from scratch").price(29.99)
                    .image("java_book.jpg").sku("BOO-JAVA-005").category(books).createdBy(1L).build();

            productRepo.saveAll(Arrays.asList(p1, p2, p3, p4, p5));
            System.out.println("Sample products created");
        }

        // ===== ADDRESSES =====
        if (addressRepo.count() == 0) {
            Address a1 = Address.builder().addLine1("123 Main St").city("New York").state("NY").country("USA").postalCode(10001).build();
            Address a2 = Address.builder().addLine1("456 Park Ave").city("Los Angeles").state("CA").country("USA").postalCode(90001).build();
            Address a3 = Address.builder().addLine1("789 Elm St").city("Chicago").state("IL").country("USA").postalCode(60007).build();
            Address a4 = Address.builder().addLine1("321 Oak St").city("Houston").state("TX").country("USA").postalCode(77001).build();
            Address a5 = Address.builder().addLine1("654 Pine St").city("Miami").state("FL").country("USA").postalCode(33101).build();
            addressRepo.saveAll(Arrays.asList(a1, a2, a3, a4, a5));
            System.out.println("Sample addresses created");
        }
    }

}
