package uz.pdp.springbootecommerce.bot.entity;

import lombok.*;
import uz.pdp.springbootecommerce.bot.baseAbs.BaseModel;
import uz.pdp.springbootecommerce.bot.enums.UserRole;

import java.util.Date;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class User extends BaseModel {
    private String fullName;
    private String userName;
    private String phoneNumber;
    private String password;
    private UserRole role;

    public User(UUID id, boolean active, Date createdAt, Date updatedAt) {
        super(id, active, createdAt, updatedAt);
    }
}
