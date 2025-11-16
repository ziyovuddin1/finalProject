package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.User;

import java.util.UUID;

public interface UserRepository extends Repository<User, UUID> {
}