package uz.pdp.springbootecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.entities.User;
import uz.pdp.springbootecommerce.exceptions.APIException;
import uz.pdp.springbootecommerce.exceptions.ResourceNotFoundException;
import uz.pdp.springbootecommerce.repo.UserRepo;
import uz.pdp.springbootecommerce.service.interfaces.UserService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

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
    public User getUserByEmail(String email) {
        return this.userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "email", email
                ));
    }
}