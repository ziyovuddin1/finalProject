package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Category;

import java.util.UUID;

public interface CategoryRepository extends Repository<Category, UUID> {
}