package uz.pdp.springbootecommerce.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import uz.pdp.springbootecommerce.bot.MainClassBot;
import uz.pdp.springbootecommerce.repo.OrderRepo;
import uz.pdp.springbootecommerce.service.impl.*;

@Configuration
@Profile("!dev")
public class BotConfig {

    private final UserServiceImpl userService;
    private final CategoryServiceImpl categoryService;
    private final ProductServiceImpl productService;
    private final ShoppingCartServiceImpl shoppingCartService;
    private final OrderServiceImpl orderService;
    private final OrderRepo orderRepo;

    public BotConfig(UserServiceImpl userService,
                     CategoryServiceImpl categoryService,
                     ProductServiceImpl productService,
                     ShoppingCartServiceImpl shoppingCartService,
                     OrderServiceImpl orderService,
                     OrderRepo orderRepo
    ) {
        this.userService = userService;
        this.categoryService = categoryService;
        this.productService = productService;
        this.shoppingCartService = shoppingCartService;
        this.orderService = orderService;
        this.orderRepo = orderRepo;
    }

    @Bean
    public MainClassBot mainClassBot() {
        return new MainClassBot(categoryService, productService, userService, shoppingCartService, orderService, orderRepo);
    }
}
