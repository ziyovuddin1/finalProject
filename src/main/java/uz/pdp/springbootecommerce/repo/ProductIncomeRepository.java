package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.ProductIncome;

import java.util.UUID;

public interface ProductIncomeRepository extends Repository<ProductIncome, UUID> {
}