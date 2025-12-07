package uz.pdp.springbootecommerce.bot;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.groupadministration.GetChat;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.DeleteMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.api.objects.User;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import uz.pdp.springbootecommerce.bot.enums.CallBackQueryStarting;
import uz.pdp.springbootecommerce.bot.enums.PhotosEnum;
import uz.pdp.springbootecommerce.dtos.AddressDto;
import uz.pdp.springbootecommerce.dtos.CategoryDto;
import uz.pdp.springbootecommerce.dtos.ProductDto;
import uz.pdp.springbootecommerce.entities.*;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.OrderRepo;
import uz.pdp.springbootecommerce.service.impl.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static uz.pdp.springbootecommerce.bot.enums.CallBackQueryStarting.*;
import static uz.pdp.springbootecommerce.bot.factory.ReplyAndInlineKeyboardFactory.createReplyKeyboard;

@Component
@RequiredArgsConstructor
public class MainClassBot extends TelegramLongPollingBot {
    // Bot cred'larini haqiqiy loyihada env/props dan oling!
    private final String BOT_TOKEN = "7772152653:AAFHaVyjmy0XaqetKOtRcPl9t0xe2W3_DvQ";
    private final String BOT_USERNAME = "finalprojectG56_bot";

    // Serivce implementatsiyalaringiz (DI orqali berilishi kerak)
    private final CategoryServiceImpl categoryService;
    private final ProductServiceImpl productService;
    private final UserServiceImpl userService;
    private final ShoppingCartServiceImpl shoppingCartService;
    private final OrderServiceImpl orderService;
    private final OrderRepo orderRepo;


    // user -> (productId -> chosenQuantity)
    private static final Map<Long, Map<Long, Long>> USER_PRODUCT_QUANTITIES = new HashMap<>();

    // UserId → input kutilmoqda flag
    private final Map<Long, Boolean> awaitingAddress = new HashMap<>();
    // UserId → vaqtinchalik AddressDto
    private final Map<Long, AddressDto> userAddresses = new HashMap<>();


    // Agar admin chat id bo'lsa xabar jo'natish mumkin, yo'q bo'lsa null
    private static final Long ADMIN_CHAT_ID = 7229356364L;

    public static final Map<Long, Contact> BOT_USERS_MAP;
    private Map<Long, Boolean> waitingForAdminRequest = new HashMap<>();
    static {
        BOT_USERS_MAP = new HashMap<>();
    }

    // Root category id (sizning Category entity Long id ishlatadi)
    private static final Long ROOT_CATEGORY_ID = 0L;

    private static final String BACK_COMMAND = "🔙 22549016";
    private static final String CUSTOMER_ROLE = "CUSTOMER";
    private static final String SELLER_ROLE = "SELLER";

    private enum UserState {
        START, AWAITING_PHONE, AWAITING_ROLE, READY
    }

    private final Map<Long, UserState> userStates = new HashMap<>();

    @Override
    public String getBotUsername() {
        return BOT_USERNAME;
    }

    @Override
    public String getBotToken() {
        return BOT_TOKEN;
    }

    @Override
    public void onRegister() {
        List<BotCommand> commands = new ArrayList<>();
        commands.add(new BotCommand("/start", "Start the bot"));
        commands.add(new BotCommand("/help", "Get help"));
        try {
            this.execute(new SetMyCommands(commands, new org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {
            throw new RuntimeException("Failed to set commands", e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                Long chatId = update.getMessage().getChatId();
                String text = update.getMessage().getText();

                if (Boolean.TRUE.equals(waitingForAdminRequest.get(chatId))) {
                    sendRequestToAdmin(chatId, text);

                    sendMessage(chatId, "Admin tez orada ko'rib chiqadi!!!");

                    waitingForAdminRequest.remove(chatId);
                } else {
                    if (text.equalsIgnoreCase("Send a request to the admin")) {
                        sendMessage(chatId, "So'rovingizni kiriting:");
                        waitingForAdminRequest.put(chatId, true);
                    }
                }
            }
            if (update.hasMessage()) {
                handleMessage(update.getMessage());
            } else if (update.hasCallbackQuery()) {
                handleCallbackQuery(update.getCallbackQuery());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendRequestToAdmin(Long userChatId, String userMessage) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(ADMIN_CHAT_ID);

        String firstName = "unknown";
        String lastName = "";

        try {
            GetChat chat = new GetChat();
            chat.setChatId(userChatId);
            org.telegram.telegrambots.meta.api.objects.Chat tgChat = execute(chat);

            firstName = tgChat.getFirstName() != null ? tgChat.getFirstName() : "unknown";
            lastName = tgChat.getLastName() != null ? tgChat.getLastName() : "";
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }

        String fullName = (firstName + " " + lastName).trim();

        String text = userMessage + "\nRequest from user: " + fullName;

        sendMessage.setText(text);

        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void handleMessage(Message message) throws TelegramApiException   {
        Long chatId = message.getChatId();
        if (awaitingAddress.getOrDefault(chatId, false) && message.hasText()) {
            AddressDto addressDto = parseAddress(message.getText());
            if (addressDto == null) {
                sendMessage(chatId, "❌ Invalid address format. Please use:\nLocation, City, State, Country");
                return;
            }

            awaitingAddress.remove(chatId);
            userAddresses.put(chatId, addressDto);

            createNewOrderWithAddress(chatId, addressDto); // order yaratish
            return;
        }

        if (message.hasContact() && userService != null && userService.isUseBefore(chatId)) {
            handleContactMessage(message, chatId);
            return;
        }

        if (message.hasText()) {
            String text = message.getText();
            switch (text) {
                case "/start" -> handleStartCommand(chatId);
                case "/help" -> sendHelpMessage(chatId);
                case "CATEGORY" -> giveRootCategories(chatId);
                case "Cart" -> cartManage(message);
                case "Orders" -> manageOrders(chatId, message.getMessageId());
                case "Send a request to the admin" -> {
                    if (!waitingForAdminRequest.getOrDefault(chatId, false)) {
                        sendMessage(chatId, "So'rovingizni kiriting:");
                        waitingForAdminRequest.put(chatId, true);
                    } else if (waitingForAdminRequest.get(chatId) && message.hasText()) {
                        sendRequestToAdmin(chatId, message.getText());
                        sendMessage(chatId, "Admin tez orada ko'rib chiqadi");
                        waitingForAdminRequest.remove(chatId);
                    }
                }
                case "Back" -> sendMenuButtons(chatId);
                case "Confirm" -> requestAddressFromUser(message.getFrom().getId());
                case "Clear cart" -> clearCart(message.getFrom().getId());
                case "Edit" -> editCart(message);
                case CUSTOMER_ROLE -> handleRoleSelection(chatId, text, message);
                default -> sendMessage(chatId, "Sorry, unknown command click /start");
            }
        }
    }

    private void editCart(Message message) {
        Long tgUserId = message.getFrom().getId();
        Long userId = userService.getUserIdByTgUser(tgUserId); // user service must map tg id to internal user id
        if (userId == null) {
            sendMessage(message.getChatId(), "User not found. Please /start first.");
            return;
        }
        ShoppingCart editedCart = shoppingCartService.getCartByUserId(userId);
        if (editedCart == null || editedCart.getShoppingCartItems() == null || editedCart.getShoppingCartItems().isEmpty()) {
            sendMessage(message.getChatId(), "Your cart is empty.");
            return;
        }

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        markup.setKeyboard(rows);

        int colCount = 2;
        int index = 0;
        List<InlineKeyboardButton> row = new ArrayList<>();
        for (ShoppingCartItem p : editedCart.getShoppingCartItems()) {
            index++;
            ProductDto product = productService.getProductById(p.getProduct().getProductId());
            InlineKeyboardButton btn = new InlineKeyboardButton();
            btn.setText(product.getName());
            btn.setCallbackData(CallBackQueryStarting.PRODUCT.getValue() + product.getProductId());
            row.add(btn);
            if (index % colCount == 0) {
                rows.add(row);
                row = new ArrayList<>();
            }
        }
        if (!row.isEmpty()) rows.add(row);

        SendMessage sendMessage = new SendMessage();
        sendMessage.setText("Select product to edit");
        sendMessage.setChatId(message.getChatId());
        sendMessage.setReplyMarkup(markup);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void editChosenProduct(CallbackQuery query) throws TelegramApiException {
        // Expecting callback like PRODUCT<id> or PRODUCT:<id>
        String data = query.getData();
        Long productId = parseProductIdFromCallback(data);
        if (productId == null) return;

        Long tgUserId = query.getFrom().getId();
        Long userId = userService.getUserIdByTgUser(tgUserId);
        if (userId == null) return;

        ShoppingCart cartByUserId = shoppingCartService.getCartByUserId(userId);
        if (cartByUserId == null) {
            sendMessage(query.getMessage().getChatId(), "Cart not found.");
            return;
        }

        ShoppingCartItem cartItem = cartByUserId.getShoppingCartItems().stream()
                .filter(item -> item.getProduct().getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        ProductDto product = productService.getProductById(productId);
        if (cartItem == null || product == null) {
            sendMessage(query.getMessage().getChatId(), "Item not found in cart.");
            return;
        }

        Long quantity = cartItem.getQuantity();
        StringBuilder sb = new StringBuilder();
        sb.append("Choose product\n");
        sb.append("Name: ").append(product.getName()).append("\n");
        sb.append("Price: ").append(product.getPrice()).append("\n");
        sb.append("Count: ").append(quantity).append("\n");
        sb.append("Total: ").append(product.getPrice() * quantity).append("\n\n");

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(getIncOrDecInlineKeyboardButtons(quantity, product.getProductId()));
        rows.add(getEditedProductInlineKeyboardButtons(product));
        markup.setKeyboard(rows);

        SendMessage sendMessage = new SendMessage();
        sendMessage.setText(sb.toString());
        sendMessage.setChatId(query.getMessage().getChatId());
        sendMessage.setReplyMarkup(markup);
        execute(sendMessage);
    }

    private List<InlineKeyboardButton> getEditedProductInlineKeyboardButtons(ProductDto product) {
        List<InlineKeyboardButton> inlineRow = new ArrayList<>();

        InlineKeyboardButton backBtn = new InlineKeyboardButton();
        backBtn.setText(BACK_COMMAND);
        backBtn.setCallbackData(CATEGORY.getValue() + product.getCategoryId());
        inlineRow.add(backBtn);

        InlineKeyboardButton saveBtn = new InlineKeyboardButton();
        saveBtn.setText("Save Changes");
        saveBtn.setCallbackData(CallBackQueryStarting.CART.getValue() + product.getProductId());
        inlineRow.add(saveBtn);
        return inlineRow;
    }

    private void handleContactMessage(Message message, Long chatId) throws TelegramApiException {
        BOT_USERS_MAP.put(chatId, message.getContact());
        userStates.put(chatId, UserState.AWAITING_ROLE);
        askForUserRole(chatId);
    }

    private void handleStartCommand(Long chatId) throws TelegramApiException {
        if (BOT_USERS_MAP.get(chatId) == null) {
            userStates.put(chatId, UserState.AWAITING_PHONE);
            sendRequestPhoneNumber(chatId);
        } else if (userService.isUseBefore(chatId)) {
            askForUserRole(chatId);
        } else {
            userStates.put(chatId, UserState.READY);
            sendMenuButtons(chatId);
        }
    }

    private void askForUserRole(Long chatId) throws TelegramApiException {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText("Select your role");
        message.setReplyMarkup(chooseUserRole());
        execute(message);
        userStates.put(chatId, UserState.AWAITING_ROLE);
    }

    private void handleRoleSelection(Long chatId, String role, Message message) {
        Contact contact = BOT_USERS_MAP.get(chatId);
        if (contact == null) {
            sendMessage(chatId, "Iltimos, avval kontaktingizni ulashing.");
            return;
        }

        String userName = message.getFrom().getUserName();
        if (userName == null) userName = " ";

        uz.pdp.springbootecommerce.bot.enums.UserRole roleEnum;
        if ("CUSTOMER".equalsIgnoreCase(role)) {
            roleEnum = uz.pdp.springbootecommerce.bot.enums.UserRole.CUSTOMER;
        } else {
            sendMessage(chatId, "Noto‘g‘ri rol tanlandi. Iltimos, qayta tanlang.");
            return;
        }

        // Userni saqlash: DI orqali userService.add() chaqiriladi
        // DI service ichida Telegram user ID (message.getFrom().getId()) saqlanishi shart
        userService.add(contact, userName, roleEnum, message.getFrom().getId());

        // User state READY
        userStates.put(chatId, UserState.READY);
        sendMenuButtons(chatId);
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) throws TelegramApiException {
        String data = callbackQuery.getData();
        Long chatId = callbackQuery.getMessage().getChatId();
        Integer messageId = callbackQuery.getMessage().getMessageId();

        if (data == null) return;

// CATEGORY tugmalari
        if (data.startsWith(CallBackQueryStarting.CATEGORY.getValue())) {
            Long categoryId;
            try {
                String idStr = data.substring(CallBackQueryStarting.CATEGORY.getLength());
                categoryId = Long.parseLong(idStr);
            } catch (NumberFormatException e) {
                categoryId = 0L; // root
            }
            editCategories(chatId, categoryId, messageId);
            return;
        }

// PRODUCT tugmalari
        if (data.startsWith(CallBackQueryStarting.PRODUCT.getValue())) {
            handleProductCallback(callbackQuery);
            return;
        }

// Cart, Inc/Dec va boshqa tugmalar
        if (data.startsWith(CallBackQueryStarting.CART.getValue()) || data.startsWith("cart")) {
            addToCart(callbackQuery);
            return;
        }

        if (data.startsWith("product:INC") || data.startsWith("product:DEC")) {
            handleProductQuantityChange(callbackQuery);
            return;
        }

        if (data.startsWith("PRODUCT_PAGE:")) {
            handleProductPagination(callbackQuery);
            return;
        }

        if (data.startsWith(ORDER.getValue())) {
            if (data.contains("add")) {
                requestAddressFromUser(chatId);
            } else {
                manageOrders(chatId, messageId);
            }
        }

    }

    private void handleProductCallback(CallbackQuery callbackQuery) throws TelegramApiException {
        String data = callbackQuery.getData();
        Long chatId = callbackQuery.getMessage().getChatId();
        int messageId = callbackQuery.getMessage().getMessageId();

        // Callback formatlari:
        // PRODUCT<id> - faqat ko‘rsatish
        // PRODUCT:INC:<id> - sonini oshirish
        // PRODUCT:DEC:<id> - sonini kamaytirish
        // PRODUCT:EDIT:<id> - edit qilish

        if (data.contains("EDIT")) {
            editChosenProduct(callbackQuery);
            return;
        }

        Long productId = parseProductIdFromCallback(data);
        if (productId == null) return;

        ProductDto product = productService.getProductById(productId);
        if (product == null) {
            sendMessage(chatId, "❌ Product topilmadi.");
            return;
        }

        // + / - tugmalari uchun quantity map
        USER_PRODUCT_QUANTITIES.putIfAbsent(chatId, new HashMap<>());
        Map<Long, Long> productMap = USER_PRODUCT_QUANTITIES.get(chatId);
        productMap.putIfAbsent(productId, 1L);

        if (data.contains("INC")) {
            Long qty = productMap.get(productId);
            if (qty < product.getQtyInStock()) qty++;
            productMap.put(productId, qty);
        } else if (data.contains("DEC")) {
            Long qty = productMap.get(productId);
            if (qty > 1) qty--;
            productMap.put(productId, qty);
        }

        // Yangilangan product message
        Long chosenQuantity = productMap.get(productId);
        updateProductMessage(chatId, messageId, product, chosenQuantity);
    }


    private void updateProductMessage(Long chatId, int messageId, ProductDto product, Long quantity) throws TelegramApiException {
        String productText = String.format(
                "Name: %s\nTotal price: %s\nIn stock: %s\nDescription: %s",
                product.getName(),
                product.getPrice() * quantity,
                product.getQtyInStock(),
                product.getDescription()
        );

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        rows.add(getIncOrDecInlineKeyboardButtons(quantity, product.getProductId()));
        rows.add(chooseCommandButtons(product));
        markup.setKeyboard(rows);

        // Avvalgi xabarni o'chiramiz (matnli yoki rasmli bo‘lishidan qat'i nazar)
        try {
            execute(new DeleteMessage(chatId.toString(), messageId));
        } catch (TelegramApiException ignored) {}

        // Agar productda rasm bo'lsa, rasm bilan yuborish
        boolean hasImage = product.getImage() != null && product.getImage().length > 0;
        if (hasImage) {
            SendPhoto sendPhoto = new SendPhoto();
            sendPhoto.setChatId(chatId.toString());
            // byte[] ni InputStream ga o‘tkazamiz
            InputStream is = new ByteArrayInputStream(product.getImage());
            sendPhoto.setPhoto(new InputFile(is, product.getName() + ".jpg"));
            sendPhoto.setCaption(productText);
            sendPhoto.setReplyMarkup(markup);
            sendPhoto.setParseMode("HTML");
            execute(sendPhoto);
        } else {
            SendMessage sendMessage = new SendMessage();
            sendMessage.setChatId(chatId.toString());
            sendMessage.setText(productText);
            sendMessage.setReplyMarkup(markup);
            sendMessage.setParseMode("HTML");
            execute(sendMessage);
        }
    }

    private void handleProductPagination(CallbackQuery callbackQuery) {
        String[] parts = callbackQuery.getData().split(":");
        if (parts.length != 3) return;

        try {
            Long categoryId = Long.valueOf(parts[1]);
            int page = Integer.parseInt(parts[2]);
            editProducts(callbackQuery.getMessage().getChatId(), callbackQuery.getMessage().getMessageId(), categoryId, page);
        } catch (NumberFormatException ignored) {}
    }

    private void handleProductQuantityChange(CallbackQuery query) throws TelegramApiException {
        String[] parts = query.getData().split(":");
        if (parts.length != 3) return;

        String action = parts[1];
        Long productId = Long.parseLong(parts[2]);
        Long chatId = query.getMessage().getChatId();
        int messageId = query.getMessage().getMessageId();

        Long tgUserId = query.getFrom().getId();
        Long userId;
        try {
            userId = userService.getUserIdByTgUser(tgUserId);
        } catch (ResourceNotFoundException e) {
            sendMessage(chatId, "❌ Siz ro‘yxatdan o‘tmagansiz.");
            return;
        }

        ShoppingCart cart = shoppingCartService.getCartByUserId(userId);
        if (cart == null) return;

        ShoppingCartItem item = cart.getShoppingCartItems().stream()
                .filter(i -> i.getProduct().getProductId().equals(productId))
                .findFirst().orElse(null);
        if (item == null) return;

        ProductDto product = productService.getProductById(productId);
        if (product == null) return;

        Long qty = item.getQuantity();
        if ("INC".equals(action) && qty < product.getQtyInStock()) qty++;
        else if ("DEC".equals(action) && qty > 1) qty--;

        item.setQuantity(qty);
        shoppingCartService.createCart(cart);

        updateProductMessage(chatId, messageId, product, qty);
    }

    @Transactional(readOnly = true)
    public void manageOrders(Long chatId, Integer messageId) throws TelegramApiException {
        Long userId = userService.getUserIdByTgUser(chatId);
        if (userId == null) {
            sendMessage(chatId, "You are not registered.");
            return;
        }

        List<Order> orders = orderRepo.findAllWithItemsAndAddressByCustomerId(userId);
        if (orders == null || orders.isEmpty()) {
            sendMessage(chatId, "You have no orders yet.");
            return;
        }

        StringBuilder ordersText = new StringBuilder("📦 Your Orders:\n\n");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd:MM:yyyy  HH:mm");

        for (Order order : orders) {
            int itemCount = order.getOrderItems() != null ? order.getOrderItems().size() : 0;

            String formattedDate = order.getCreatedAt() != null
                    ? order.getCreatedAt().format(formatter)
                    : "unknown";

            ordersText.append(String.format(
                    "📅 Date: %s\n" +
                            "🆔 Order id: %s\n" +
                            "💰 Total: %s\n" +
                            "🛒 Items: %d\n" +
                            "📦 Status: %s\n\n",
                    formattedDate,
                    order.getOrderId(),
                    order.getTotal(),
                    itemCount,
                    order.getOrderStatus()
            ));
        }

        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(ordersText.toString());
        message.setParseMode("HTML");

        execute(message);
    }

    @Transactional
    public void createNewOrderWithAddress(Long tgUserId, AddressDto addressDto) {
        Long userId = userService.getUserIdByTgUser(tgUserId);
        ShoppingCart cart = shoppingCartService.getCartByUserId(userId); // Lazy fetch ishlaydi

        if (cart == null || cart.getShoppingCartItems() == null || cart.getShoppingCartItems().isEmpty()) {
            sendMessage(tgUserId, "🛒 Your cart is empty. Add products first.");
            return;
        }

        try {
            Address address = userService.convertToAddressEntity(addressDto);

            // Order yaratish va orderItems snapshot
            Order newOrder = orderService.createOrderFromCart(userId, cart, address);

            // Vaqtinchalik maplarni tozalash
            USER_PRODUCT_QUANTITIES.remove(tgUserId);
            userAddresses.remove(tgUserId);

            sendMessage(tgUserId, String.format(
                    "✅ Order #%s created successfully!\nTotal: %s\nThank you for your purchase!",
                    newOrder.getOrderId(), newOrder.getTotal()
            ));

            sendMenuButtons(tgUserId);

        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(tgUserId, "❌ Failed to create order. Try again later.");
        }
    }

    private void requestAddressFromUser(Long tgUserId) {
        sendMessage(tgUserId,
                "📍 Please enter your delivery address in the format:\nLocation, City, State, Country"
        );
        awaitingAddress.put(tgUserId, true); // foydalanuvchi inputini kutish
    }

    private AddressDto parseAddress(String text) {
        try {
            String[] parts = text.split(",");
            if (parts.length != 4) return null;

            AddressDto dto = AddressDto.builder()
                    .location(parts[0].trim())
                    .city(parts[1].trim())
                    .state(parts[2].trim())
                    .country(parts[3].trim())
                    .build();
            return dto;
        } catch (Exception e) {
            return null;
        }
    }

    @Transactional
    public void clearCart(Long tgUserId) {
        USER_PRODUCT_QUANTITIES.remove(tgUserId);

        Long userId = userService.getUserIdByTgUser(tgUserId);
        if (userId != null) {
            shoppingCartService.deleteCart(userId);
        }

        sendMessage(tgUserId, "🛒 Your cart has been cleared.");
    }

    private void sendHelpMessage(Long chatId) throws TelegramApiException {
        String helpText = """
                🤖 <b>Bazar24 Bot Help</b> 🤖
                
                <b>Available Commands:</b>
                /start - Start the bot
                /help - Show this help message
                
                <b>Main Menu:</b>
                🛍️ <b>Products</b> - Browse available products
                🛒 <b>Cart</b> - View your shopping cart
                📦 <b>Orders</b> - View your order history
                
                For any issues, please contact support.
                """;

        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(helpText);
        message.setParseMode("HTML");
        execute(message);
    }

    private static ReplyKeyboardMarkup chooseUserRole() {
        ReplyKeyboardMarkup markup = createReplyKeyboard(List.of(CUSTOMER_ROLE), 2);
        markup.setOneTimeKeyboard(true);
        return markup;
    }

    private void sendRequestPhoneNumber(Long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText("Send your phone number:");

        KeyboardButton phoneButton = new KeyboardButton("📱 Share Phone Number");
        phoneButton.setRequestContact(true);

        KeyboardRow row = new KeyboardRow();
        row.add(phoneButton);

        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup();
        markup.setKeyboard(List.of(row));
        markup.setResizeKeyboard(true);
        markup.setOneTimeKeyboard(true);

        message.setReplyMarkup(markup);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private List<InlineKeyboardButton> chooseCommandButtons(ProductDto product) {
        List<InlineKeyboardButton> inlineRow = new ArrayList<>();

        InlineKeyboardButton backBtn = new InlineKeyboardButton();
        backBtn.setText(BACK_COMMAND);

        // Product faqat categoryId saqlaydi, parentCategory uchun categoryService dan olish kerak
        Long parentCategoryId = ROOT_CATEGORY_ID;
        try {
            CategoryDto category = categoryService.getCategoryById(product.getCategoryId());
            if (category != null && category.getParentCategory() != null) {
                parentCategoryId = category.getParentCategory().getCategoryId();
            }
        } catch (ResourceNotFoundException ignored) {}

        backBtn.setCallbackData(CATEGORY.getValue() + parentCategoryId);
        inlineRow.add(backBtn);

        InlineKeyboardButton addToCartBtn = new InlineKeyboardButton();
        addToCartBtn.setText("Add to Cart");
        addToCartBtn.setCallbackData(CallBackQueryStarting.CART.getValue() + product.getProductId());
        inlineRow.add(addToCartBtn);

        return inlineRow;
    }

    private void addToCart(CallbackQuery query) {
        Long chatId = query.getMessage().getChatId();
        Long tgUserId = query.getFrom().getId(); // telegram ID

        // User mappingni olish
        Long userId = userService.getUserIdByTgUser(tgUserId);
        if (userId == null) {
            sendMessage(chatId, "❌ Siz ro‘yxatdan o‘tmagansiz. /start tugmasini bosing.");
            return;
        }

        // Product ID olish
        String data = query.getData();
        Long productId;
        try {
            if (data.startsWith(CallBackQueryStarting.CART.getValue()))
                productId = Long.parseLong(data.substring(CallBackQueryStarting.CART.getLength()));
            else
                productId = Long.parseLong(data.substring("cart".length()));
        } catch (NumberFormatException e) {
            sendMessage(chatId, "❌ Product id xato.");
            return;
        }

        // Product entity-ni DB dan fetch qilish (Lazy safe)
        ProductDto productDto = productService.getProductById(productId);
        Product productEntity = productService.productDtoToEntity(productDto);
        if (productEntity == null) {
            sendMessage(chatId, "❌ Product topilmadi.");
            return;
        }

        // Shopping cart olish yoki yaratish (transaction ichida)
        ShoppingCart cart = shoppingCartService.getCartByUserId(userId);
        if (cart == null) {
            Customer customer = userService.getCustomerByUserId(userId); // persisted entity
            cart = new ShoppingCart();
            cart.setCustomer(customer);
            cart.setShoppingCartItems(new ArrayList<>());
            shoppingCartService.createCart(cart);
        }

        // Mahsulotni cart ga qo‘shish
        Optional<ShoppingCartItem> existing = cart.getShoppingCartItems().stream()
                .filter(i -> i.getProduct().getProductId().equals(productId))
                .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + 1);
        } else {
            ShoppingCartItem newItem = new ShoppingCartItem();
            newItem.setProduct(productEntity); // Lazy safe entity
            newItem.setQuantity(1L);
            newItem.setShoppingCart(cart);
            cart.getShoppingCartItems().add(newItem);
        }

        // Cartni saqlash
        shoppingCartService.createCart(cart);

        // Botga xabar yuborish
        sendMessage(chatId, "✅ " + productEntity.getName() + " savatga qo‘shildi.");
    }

    @Transactional(readOnly = true)
    public void cartManage(Message message) {
        User user = message.getFrom();
        Long chatId = message.getChatId();

        Long userId = userService.getUserIdByTgUser(user.getId());
        ShoppingCart cart = shoppingCartService.getCartByUserId(userId);

        if (cart == null || cart.getShoppingCartItems() == null || cart.getShoppingCartItems().isEmpty()) {
            sendMessage(chatId, "🛒 Your cart is empty.");
            return;
        }

        StringBuilder printCart = new StringBuilder();
        double totalCartPrice = 0;

        printCart.append("<b>🛒 Your Cart:</b>\n\n");

        int index = 1;
        for (ShoppingCartItem item : cart.getShoppingCartItems()) {
            ProductDto product = productService.getProductById(item.getProduct().getProductId());
            long count = item.getQuantity();
            double totalPrice = product.getPrice() * count;
            totalCartPrice += totalPrice;

            printCart.append("🔹 <b>Product #").append(index++).append("</b>\n");
            printCart.append("Name:     ").append(product.getName()).append("\n");
            printCart.append("Price:    ").append(product.getPrice()).append("\n");
            printCart.append("Count:    ").append(count).append("\n");
            printCart.append("Total:    ").append(totalPrice).append("\n\n");
        }

        printCart.append("<b>🧾 Total Cart Price: ").append(totalCartPrice).append("</b>");
        ReplyKeyboardMarkup markup = sendButtonsForCart(chatId);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId.toString());
        sendMessage.setReplyMarkup(markup);
        sendMessage.setText(printCart.toString());
        sendMessage.setParseMode("HTML");

        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }

    }

    private ReplyKeyboardMarkup sendButtonsForCart(Long chatId) {
        ReplyKeyboardMarkup markup = new ReplyKeyboardMarkup();
        markup.setResizeKeyboard(true);
        markup.setOneTimeKeyboard(true);
        List<KeyboardRow> rows = new ArrayList<>();

        KeyboardRow row1 = new KeyboardRow();
        row1.add(new KeyboardButton("Confirm"));
        rows.add(row1);

        KeyboardRow row2 = new KeyboardRow();
        row2.add(new KeyboardButton("Clear cart"));
        rows.add(row2);

        KeyboardRow row3 = new KeyboardRow();
        row3.add(new KeyboardButton("Back"));
        row3.add(new KeyboardButton("Edit"));
        rows.add(row3);

        markup.setKeyboard(rows);
        return markup;
    }

    public void sendMenuButtons(Long chatId) {
        SendMessage sendMessage = new SendMessage();
        ReplyKeyboardMarkup r = new ReplyKeyboardMarkup();
        r.setResizeKeyboard(true);
        r.setOneTimeKeyboard(false);
        List<KeyboardRow> rows = new ArrayList<>();
        r.setKeyboard(rows);
        KeyboardRow row = new KeyboardRow();
        row.add("CATEGORY");
        rows.add(row);
        row = new KeyboardRow();
        row.add("Cart");
        row.add("Orders");
        rows.add(row);
        row = new KeyboardRow();
        row.add("Send a request to the admin");
        rows.add(row);
        sendMessage.setChatId(chatId.toString());
        sendMessage.setReplyMarkup(r);
        sendMessage.setText("Select a button");
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private List<InlineKeyboardButton> getIncOrDecInlineKeyboardButtons(Long chosenQuantity, Long productId) {
        List<InlineKeyboardButton> row = new ArrayList<>();

        InlineKeyboardButton minus = new InlineKeyboardButton("-");
        minus.setCallbackData(PRODUCT.getValue() + ":DEC:" + productId);
        row.add(minus);

        InlineKeyboardButton count = new InlineKeyboardButton(String.valueOf(chosenQuantity));
        count.setCallbackData("IGNORE");
        row.add(count);

        InlineKeyboardButton plus = new InlineKeyboardButton("+");
        plus.setCallbackData(PRODUCT.getValue() + ":INC:" + productId);
        row.add(plus);
        return row;
    }

    public void editProducts(Long chatId, Integer messageId, Long categoryId, int page) {
        List<ProductDto> allProducts = productService.getProductsByCategory(categoryId);

        if (allProducts == null || allProducts.isEmpty()) {
            sendMessage(chatId, "Sorry. There are no products yet!");
            return;
        }

        int pageSize = 7;
        int fromIndex = page * pageSize;
        if (fromIndex >= allProducts.size()) {
            sendMessage(chatId, "No products on this page.");
            return;
        }

        int toIndex = Math.min(fromIndex + pageSize, allProducts.size());
        List<ProductDto> pageProducts = allProducts.subList(fromIndex, toIndex);

        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        keyboard.addAll(createProductButtons(pageProducts));
        List<InlineKeyboardButton> navRow = createNavigationButtons(categoryId, page, toIndex, allProducts.size());
        if (!navRow.isEmpty()) keyboard.add(navRow);

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(keyboard);
        sendOrEditMessageForProduct(chatId, messageId, markup, page == 0);
    }

    private List<List<InlineKeyboardButton>> createProductButtons(List<ProductDto> products) {
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        for (int i = 0; i < products.size(); i += 2) {
            List<InlineKeyboardButton> row = new ArrayList<>();

            ProductDto p1 = products.get(i);
            row.add(button(p1.getName(), CallBackQueryStarting.PRODUCT.getValue() + p1.getProductId()));

            if (i + 1 < products.size()) {
                ProductDto p2 = products.get(i + 1);
                row.add(button(p2.getName(), CallBackQueryStarting.PRODUCT.getValue() + p2.getProductId()));
            }

            keyboard.add(row);
        }
        return keyboard;
    }

    private List<InlineKeyboardButton> createNavigationButtons(Long categoryId, int page, int toIndex, int totalSize) {
        List<InlineKeyboardButton> navRow = new ArrayList<>();

        if (page == 0) {
            navRow.add(button("⬅️", CallBackQueryStarting.CATEGORY.getValue() + categoryId));
        } else {
            navRow.add(button("⬅️", "PRODUCT_PAGE:" + categoryId + ":" + (page - 1)));
        }

        if (toIndex < totalSize) {
            navRow.add(button("➡️", "PRODUCT_PAGE:" + categoryId + ":" + (page + 1)));
        }

        return navRow;
    }

    private InlineKeyboardButton button(String text, String data) {
        InlineKeyboardButton button = new InlineKeyboardButton(text);
        button.setCallbackData(data);
        return button;
    }

    private void sendOrEditMessageForProduct(Long chatId, Integer messageId, InlineKeyboardMarkup markup, boolean isNewMessage) {
        try {
            if (isNewMessage) {
                SendMessage message = new SendMessage(chatId.toString(), "🛍️ Select a product:");
                message.setReplyMarkup(markup);
                try { execute(new DeleteMessage(chatId.toString(), messageId)); } catch (Exception ignored) {}
                execute(message);
            } else {
                EditMessageText message = new EditMessageText();
                message.setChatId(chatId.toString());
                message.setMessageId(messageId);
                message.setText("🛍️ Select a product:");
                message.setReplyMarkup(markup);
                execute(message);
            }
        } catch (TelegramApiException e) {
            throw new RuntimeException("Failed to send or edit message", e);
        }
    }

    public void sendCategoryPhoto(Long chatId, String text, PhotosEnum photo, InlineKeyboardMarkup markup) {
        try {
            InputStream is = getClass().getClassLoader()
                    .getResourceAsStream("static/finalproject/" + photo.getUrl().replace("static/finalproject/", ""));
            if (is != null) {
                SendPhoto message = new SendPhoto();
                message.setChatId(chatId.toString());
                message.setReplyMarkup(markup);
                message.setCaption(text);
                message.setPhoto(new InputFile(is, photo.getUrl()));
                message.setParseMode("HTML");
                execute(message);
            } else {
                sendMessage(chatId, text); // fallback
            }
        } catch (TelegramApiException e) {
            e.printStackTrace();
            sendMessage(chatId, text);
        }
    }

    public void sendMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);
        message.setParseMode("HTML");

        try {
            execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    public void giveRootCategories(Long chatId) {
        List<CategoryDto> rootCategories = categoryService.getCategoriesByParentId(0L);

        if (rootCategories.isEmpty()) {
            sendMessage(chatId, "Hech qanday kategoriyalar mavjud emas.");
            return;
        }

        InlineKeyboardMarkup markup = createCategoryKeyboard(rootCategories, 3);

        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText("📂 Kategoriyalardan birini tanlang:");
        message.setReplyMarkup(markup);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }

    }

    public void editCategories(Long chatId, Long categoryId, Integer messageId) {
        CategoryDto categoryById = null;
        if (categoryId != null && categoryId != 0L) {
            try {
                categoryById = categoryService.getCategoryById(categoryId);
            } catch (ResourceNotFoundException e) {
                sendMessage(chatId, "❌ Category not found.");
                return;
            }
        }

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();

        if (categoryById == null) {
            List<CategoryDto> allCategories = categoryService.getAllCategories();
            for (CategoryDto cat : allCategories) {
                InlineKeyboardButton btn = new InlineKeyboardButton(cat.getName());
                btn.setCallbackData(CallBackQueryStarting.CATEGORY.getValue() + cat.getCategoryId());
                keyboard.add(List.of(btn));
            }
        } else {
            List<ProductDto> products = productService.getProductsByCategory(categoryById.getCategoryId());
            if (!products.isEmpty()) {
                for (ProductDto product : products) {
                    InlineKeyboardButton productBtn = new InlineKeyboardButton(product.getName());
                    productBtn.setCallbackData(CallBackQueryStarting.PRODUCT.getValue() + product.getProductId());
                    keyboard.add(List.of(productBtn));
                }
            } else {
                InlineKeyboardButton noProductBtn = new InlineKeyboardButton("❌ No products");
                noProductBtn.setCallbackData("NO_ACTION");
                keyboard.add(List.of(noProductBtn));
            }
        }

        InlineKeyboardButton backBtn = new InlineKeyboardButton("🔙 Back");
        Long parentId = (categoryById != null && categoryById.getParentCategory() != null)
                ? categoryById.getParentCategory().getCategoryId()
                : 0L;
        backBtn.setCallbackData(CallBackQueryStarting.CATEGORY.getValue() + parentId);
        keyboard.add(List.of(backBtn));

        markup.setKeyboard(keyboard);

        try {
            execute(new DeleteMessage(chatId.toString(), messageId));

            if (categoryById != null) {
                PhotosEnum photo = PhotosEnum.getByCategoryName(categoryById.getName());
                sendCategoryPhoto(chatId, "📂 " + categoryById.getName(), photo, markup);
            } else {
                SendMessage message = new SendMessage();
                message.setChatId(chatId.toString());
                message.setText("📂 Select a category:");
                message.setReplyMarkup(markup);
                execute(message);
            }
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }

    }

    private InlineKeyboardMarkup createCategoryKeyboard(List<CategoryDto> categories, int maxCols) {
        List<List<InlineKeyboardButton>> keyboard = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();
        int count = 0;

        for (CategoryDto category : categories) {
            InlineKeyboardButton btn = new InlineKeyboardButton(category.getName());
            btn.setCallbackData(CallBackQueryStarting.CATEGORY.getValue() + category.getCategoryId());
            row.add(btn);
            count++;

            if (count % maxCols == 0) {
                keyboard.add(row);
                row = new ArrayList<>();
            }

        }
        if (!row.isEmpty()) keyboard.add(row);

        InlineKeyboardMarkup markup = new InlineKeyboardMarkup();
        markup.setKeyboard(keyboard);
        return markup;
    }

    private Long parseProductIdFromCallback(String data) {
        if (data.startsWith(PRODUCT.getValue() + ":")) {
            String[] parts = data.split(":");
            if (parts.length == 3) {
                try {
                    return Long.valueOf(parts[2]); // oxirgi qism id bo'ladi
                } catch (NumberFormatException ignored) {}
            }
        } else if (data.startsWith(PRODUCT.getValue())) {
            try {
                return Long.valueOf(data.substring(PRODUCT.getLength()));
            } catch (NumberFormatException ignored) {}
        }
        return null;
    }

}
