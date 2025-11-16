package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Product;

import java.util.UUID;

public interface ProductRepository extends Repository<Product, UUID> {
}