package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.ProductOutcome;

import java.util.UUID;

public interface ProductOutcomeRepository extends Repository<ProductOutcome, UUID> {
}