package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Payment;

import java.util.UUID;

public interface PaymentRepository extends Repository<Payment, UUID> {
}