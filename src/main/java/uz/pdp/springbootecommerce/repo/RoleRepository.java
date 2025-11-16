package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Role;

import java.util.UUID;

public interface RoleRepository extends Repository<Role, UUID> {
}