package uz.pdp.springbootecommerce.repo;

import org.springframework.data.repository.Repository;
import uz.pdp.springbootecommerce.entitys.Attachment;

import java.util.UUID;

public interface AttachmentRepository extends Repository<Attachment, UUID> {
}