package uz.pdp.springbootecommerce.bot.baseAbs;

import lombok.Data;

import java.util.Date;
import java.util.UUID;
@Data
public abstract class BaseModel {
    private final UUID id;
    private boolean isActive;
    private Date createdAt;
    private Date updatedAt;

    public BaseModel(UUID id, boolean active, Date createdAt, Date updatedAt) {
        this.id = id;
        this.isActive = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
