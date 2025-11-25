package uz.pdp.springbootecommerce.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import uz.pdp.springbootecommerce.entities.Address;

@Repository
public interface AddressRepo extends JpaRepository<Address, Long> { }