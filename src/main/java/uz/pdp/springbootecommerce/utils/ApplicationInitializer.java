package uz.pdp.springbootecommerce.utils;

import lombok.NonNull;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.dtos.NewCustomerDto;
import uz.pdp.springbootecommerce.entities.*;
import uz.pdp.springbootecommerce.repo.*;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

@Component
@Profile("dev")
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

    @SneakyThrows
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
    public void insertInitialData() throws IOException {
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
            byte[] imageByte1, imageByte2, imageByte3, imageByte4, imageByte5;

            try (InputStream is1 = new ClassPathResource("templates/finalproject/Electronics.jpeg").getInputStream();
                 InputStream is2 = new ClassPathResource("templates/finalproject/Balls.jpeg").getInputStream();
                 InputStream is3 = new ClassPathResource("templates/finalproject/Laptops.jpeg").getInputStream();
                 InputStream is4 = new ClassPathResource("templates/finalproject/Dolls.jpeg").getInputStream();
                 InputStream is5 = new ClassPathResource("templates/finalproject/Smartphones.jpeg").getInputStream()) {

                imageByte1 = is1.readAllBytes();
                imageByte2 = is2.readAllBytes();
                imageByte3 = is3.readAllBytes();
                imageByte4 = is4.readAllBytes();
                imageByte5 = is5.readAllBytes();

                Category cat1 = Category.builder()
                        .name("Electronics")
                        .active(true)
                        .description("Electronics nimadir")
                        .image(imageByte1)
                        .build();
                Category cat2 = Category.builder()
                        .name("Balls")
                        .active(true)
                        .description("Balls nimadir")
                        .image(imageByte2)
                        .build();
                Category cat3 = Category.builder()
                        .name("Laptops")
                        .active(true)
                        .description("Laptops nimadir")
                        .image(imageByte3)
                        .build();
                Category cat4 = Category.builder()
                        .name("Dolls")
                        .active(true)
                        .description("Dolls nimadir")
                        .image(imageByte4)
                        .build();
                Category cat5 = Category.builder()
                        .name("Smartphones")
                        .active(true)
                        .description("Smartphones nimadir")
                        .image(imageByte5)
                        .build();
                categoryRepo.saveAll(Arrays.asList(cat1, cat2, cat3, cat4, cat5));
                System.out.println("Sample categories created");
            }
        }
        // ===== PRODUCTS =====
        if (productRepo.count() == 0) {
                byte[] prodImg1, prodImg2, prodImg3, prodImg4, prodImg5;
                try (InputStream is1 = new ClassPathResource("templates/finalproject/Samsung phones.jpeg").getInputStream();
                     InputStream is2 = new ClassPathResource("templates/finalproject/Dell laptops.jpeg").getInputStream();
                     InputStream is3 = new ClassPathResource("templates/finalproject/Laptops.jpeg").getInputStream();
                     InputStream is4 = new ClassPathResource("templates/finalproject/Apple phones.jpeg").getInputStream();
                     InputStream is5 = new ClassPathResource("templates/finalproject/Baby dolls.jpeg").getInputStream()) {

                    prodImg1 = is1.readAllBytes();
                    prodImg2 = is2.readAllBytes();
                    prodImg3 = is3.readAllBytes();
                    prodImg4 = is4.readAllBytes();
                    prodImg5 = is5.readAllBytes();


                    Category category = categoryRepo.findByName("Electronics").
                            orElseThrow(() -> new RuntimeException("Category not found"));


                    Product p1 = Product.builder()
                            .name("Smartphone")
                            .description("Latesvsdvt").price(699.99)
                            .image(prodImg1)
                            .qtyInStock(10)
                            .createdBy(1L)
                            .category(category)
                            .build();
                    Product p2 = Product.builder()
                            .name("Balls")
                            .description("Latestvdzvcsd").price(123.99)
                            .image(prodImg2)
                            .qtyInStock(10)
                            .createdBy(1L)
                            .category(category)
                            .build();
                    Product p3 = Product.builder()
                            .name("Laptops")
                            .description("Latestuahckch").price(1200)
                            .image(prodImg3)
                            .qtyInStock(10)
                            .createdBy(1L)
                            .category(category)
                            .build();
                    Product p4 = Product.builder()
                            .name("Smartphone")
                            .description("Latest vsdvsvsmavdsvrtphone").price(1122)
                            .image(prodImg4)
                            .qtyInStock(10)
                            .createdBy(1L)
                            .category(category)
                            .build();
                    Product p5 = Product.builder()
                            .name("Smartphone")
                            .description("Latest svsvd").price(112)
                            .image(prodImg5)
                            .qtyInStock(10)
                            .createdBy(1L)
                            .category(category)
                            .build();

                    productRepo.saveAll(Arrays.asList(p1, p2, p3, p4, p5));
                    System.out.println("Sample products created");
                }
            }
        // ===== ADDRESSES =====
        if (addressRepo.count() == 0) {
                    Address a1 = Address.builder()
                            .location("Samsung1")
                            .city("Samsung1")
                            .state("Samsung1")
                            .country("Samsung1")
                            .build();
                    Address a2 = Address.builder()
                            .location("Samsung2")
                            .city("Samsung2")
                            .state("Samsung2")
                            .country("Samsung2")
                            .build();
                    Address a3 = Address.builder()
                            .location("Samsung3")
                            .city("Samsung3")
                            .state("Samsung3")
                            .country("Samsung3")
                            .build();
                    Address a4 = Address.builder()
                            .location("Samsung4")
                            .city("Samsung4")
                            .state("Samsung4")
                            .country("Samsung4")
                            .build();
                    Address a5 = Address.builder()
                            .location("Samsung5")
                            .city("Samsung5")
                            .state("Samsung5")
                            .country("Samsung5")
                            .build();
                    addressRepo.saveAll(Arrays.asList(a1, a2, a3, a4, a5));
                    System.out.println("Sample addresses created");

                }
    }
}