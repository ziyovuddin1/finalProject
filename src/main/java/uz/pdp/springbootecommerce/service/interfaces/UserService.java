package uz.pdp.springbootecommerce.service.interfaces;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.NonNull;
import org.telegram.telegrambots.meta.api.objects.Contact;
import uz.pdp.springbootecommerce.bot.enums.UserRole;
import uz.pdp.springbootecommerce.dtos.AddressDto;
import uz.pdp.springbootecommerce.entities.Address;
import uz.pdp.springbootecommerce.entities.Customer;
import uz.pdp.springbootecommerce.entities.User;

import java.util.List;

public interface UserService {
    User createUser(User user);

    User updateUser(User user, Long userId);

    boolean deleteUser(Long userId);

    User getUserByEmail(String email);

    User getUserById(Long userId);

    List<User> getAllUsers();

    boolean existsByEmail(@NotBlank(message = "Email address is required") @Email(message = "Email address is not valid",
            regexp = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    ) String email);
    
    boolean isUseBefore(Long userId);
    Long getUserIdByTgUser(Long userId);
    uz.pdp.springbootecommerce.bot.entity.User getById(Long userId);


    User add(Contact contact, String userName, UserRole userRole, Long chatId);
    boolean getUserRole(@NonNull Long id);

    Customer getCustomerByUserId(Long userId);

    Address convertToAddressEntity(AddressDto addressDto);
}