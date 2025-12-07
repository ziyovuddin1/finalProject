package uz.pdp.springbootecommerce.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import uz.pdp.springbootecommerce.entities.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepo extends JpaRepository<Category, Long> {

    List<Category> findAllByParentCategoryIsNull();
    Page<Category> findAllByParentCategoryIsNull(Pageable pageable);

    @Transactional(readOnly = true)
    Optional<Category> findByName(String name);

    List<Category> findAllByParentCategory_CategoryId(Long parentId);

}