package uz.pdp.springbootecommerce.service.impl;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.telegram.telegrambots.meta.api.objects.Contact;
import uz.pdp.springbootecommerce.bot.enums.UserRole;
import uz.pdp.springbootecommerce.dtos.AddressDto;
import uz.pdp.springbootecommerce.entities.Address;
import uz.pdp.springbootecommerce.entities.Customer;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.CustomerRepo;
import uz.pdp.springbootecommerce.repo.UserRepo;
import uz.pdp.springbootecommerce.service.interfaces.CustomerService;
import uz.pdp.springbootecommerce.service.interfaces.UserService;
import uz.pdp.springbootecommerce.utils.AppConstant;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static uz.pdp.springbootecommerce.bot.MainClassBot.BOT_USERS_MAP;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final CustomerRepo customerRepo;
    private final CustomerService customerService;

    @Override
    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if(this.userRepo.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
            throw new APIException("User with email " + user.getEmail() + " already exists", HttpStatus.BAD_REQUEST);
        }
        return this.userRepo.save(user);
    }

    @Override
    public User updateUser(User user, Long userId) {

        User savedUser = this.userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User", "userId", userId
                ));

        savedUser.setEmail(user.getEmail());
        savedUser.setRole(user.getRole());
        if (!savedUser.getPassword().equals(user.getPassword())) {
            savedUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return this.userRepo.save(savedUser);
    }

    @Override
    public boolean deleteUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Invalid userId received to delete user : null");
        }
        try{
            this.userRepo.deleteById(userId);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        return this.userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "userId", userId
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return this.userRepo.findAll();
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepo.existsByEmail(email);
    }

    @Override
    public boolean isUseBefore(Long userId) {
        return userRepo.findById(userId).isEmpty();
    }

    @Override
    public Long getUserIdByTgUser(Long tgUserId) {
        return userRepo.findByTgUserId(tgUserId)
                .map(User::getUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "tgUserId", tgUserId));
    }


    @Override
    public uz.pdp.springbootecommerce.bot.entity.User getById(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Map entity.User -> bot.entity.User
        uz.pdp.springbootecommerce.bot.entity.User botUser = new uz.pdp.springbootecommerce.bot.entity.User(
                UUID.randomUUID(), true, java.util.Date.from(user.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant()),
                java.util.Date.from(user.getUpdatedAt().atZone(java.time.ZoneId.systemDefault()).toInstant())
        );

        botUser.setUserName(user.getUsername()); // email
        botUser.setFullName(user.getUsername()); // agar fullName yo‘q bo‘lsa email bilan to‘ldirish mumkin
        botUser.setPassword(user.getPassword());
        botUser.setRole(uz.pdp.springbootecommerce.bot.enums.UserRole.valueOf(user.getRole().name()));

        return botUser;
    }
/*
    @Override
    public User add(Contact contact, String userName, UserRole userRole, Long chatId) {
        if (contact == null || contact.getPhoneNumber() == null) {
            throw new IllegalArgumentException("Contact va telefon raqam bo'sh bo'lishi mumkin emas");
        }

        String email = contact.getPhoneNumber() + "@telegram.local";

        Optional<User> existingUser = userRepo.findByEmail(email);
        if (existingUser.isPresent()) {
            BOT_USERS_MAP.put(chatId, contact);
            return existingUser.get();
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("defaultpassword"));
        user.setRole(AppConstant.Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setTgUserId(chatId);

        User savedUser = userRepo.save(user);

        if (userRole == UserRole.CUSTOMER) {
            Customer customer = new Customer();
            customer.setUser(savedUser);
            customer.setEmail(email);
            customer.setPhoneNumber(contact.getPhoneNumber());
            customer.setFirstName(contact.getFirstName() != null ? contact.getFirstName() : "NoName");
            customer.setLastName(contact.getLastName() != null ? contact.getLastName() : "NoLastName");
            customer.setCreatedAt(LocalDateTime.now());
            customer.setUpdatedAt(LocalDateTime.now());

            customerService.save(customer);
        }

        BOT_USERS_MAP.put(chatId, contact);

        return savedUser;
    }*/

    @Override
    public User add(Contact contact, String userName, UserRole userRole, Long chatId) {
        if (contact == null || contact.getPhoneNumber() == null) {
            throw new IllegalArgumentException("Contact va telefon raqam bo'sh bo'lishi mumkin emas");
        }

        String email = contact.getPhoneNumber() + "@telegram.local"; // Telegram ID bilan unikal email

        // Agar user allaqachon mavjud bo'lsa, uni qaytarish
        Optional<User> existingUser = userRepo.findByEmail(email);
        if (existingUser.isPresent()) {
            BOT_USERS_MAP.put(chatId, contact);
            return existingUser.get();
        }

        // Yangi user yaratish
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("defaultpassword"));
        user.setRole(AppConstant.Role.USER);
        user.setTgUserId(chatId);  // Telegram user ID saqlash
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = userRepo.save(user);

        // Agar CUSTOMER bo'lsa, Customer entity yaratish va bazaga saqlash
        if (userRole == UserRole.CUSTOMER) {
            Customer customer = new Customer();
            customer.setUser(savedUser);
            customer.setEmail(email);
            customer.setPhoneNumber(contact.getPhoneNumber());
            customer.setFirstName(contact.getFirstName() != null ? contact.getFirstName() : "NoName");
            customer.setLastName(contact.getLastName() != null ? contact.getLastName() : "NoLastName");
            customer.setCreatedAt(LocalDateTime.now());
            customer.setUpdatedAt(LocalDateTime.now());

            customerService.save(customer); // ⚡ Avval saqlaymiz, keyin ShoppingCart-ga bog‘laymiz
        }

        BOT_USERS_MAP.put(chatId, contact);

        return savedUser;
    }




    @Override
    public boolean getUserRole(@NonNull Long id) {
        return userRepo.findById(id)
                .map(user -> user.getRole().equals(UserRole.SELLER))
                .orElse(false); // foydalanuvchi topilmasa false
    }

    /*@Override
    public Customer getCustomerByUserId(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Agar Customer entity yo‘q bo‘lsa, yangi Customer obyekti yaratish
        Customer customer = new Customer();
        customer.setUser(user);
        return customer;
    }*/

    @Override
    public Customer getCustomerByUserId(Long userId) {
        return customerRepo.findByUser_UserId(userId);
    }

    @Override
    public Address convertToAddressEntity(AddressDto addressDto) {
        if (addressDto == null) return null;
        Address address = new Address();
        address.setLocation(addressDto.getLocation());
        address.setCity(addressDto.getCity());
        address.setState(addressDto.getState());
        address.setCountry(addressDto.getCountry());
        return address;
    }


    @Override
    public User getUserByEmail(String email) {
        return this.userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email
                ));
    }
}