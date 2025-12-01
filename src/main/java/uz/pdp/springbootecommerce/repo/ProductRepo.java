package uz.pdp.springbootecommerce.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.springbootecommerce.entities.Product;

import java.util.List;

public interface ProductRepo extends JpaRepository<Product, Long> {

    List<Product> findByNameIsContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description, Pageable pageable);

    List<Product> findByCategoryCategoryId(long categoryId);

    Page<Product> findByCategoryCategoryId(long categoryId, Pageable pageable);

}