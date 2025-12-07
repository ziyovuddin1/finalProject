package uz.pdp.springbootecommerce.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uz.pdp.springbootecommerce.entities.Order;

import java.util.List;
import java.util.Map;


public interface OrderRepo extends JpaRepository<Order, Long> {
    List<Order> findAllByCustomer_CustomerId(Long customerId);
    Page<Order> findAllByCustomer_CustomerId(Pageable pageable, Long customerId);

    @Query(value = "SELECT SUM(o.total) FROM \"order\" o", nativeQuery = true)
    Double getTotalIncome();

    @Query(
            value = """
                SELECT 
                    TO_CHAR(o.created_at, 'YYYY-MM') AS date,
                    SUM(o.total) AS income
                FROM "order" o
                GROUP BY TO_CHAR(o.created_at, 'YYYY-MM')
                ORDER BY date 
            """,
            nativeQuery = true
    )
    List<Map<String, Double>> getTotalIncomeByMonth();

    @Query("SELECT o FROM orders o " +
            "LEFT JOIN FETCH o.orderItems " +
            "LEFT JOIN FETCH o.address " +
            "WHERE o.customer.customerId = :customerId")
    List<Order> findAllWithItemsAndAddressByCustomerId(@Param("customerId") Long customerId);

}