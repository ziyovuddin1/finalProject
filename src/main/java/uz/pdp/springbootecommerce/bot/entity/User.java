package uz.pdp.springbootecommerce.bot.entity;

import lombok.*;
import uz.pdp.springbootecommerce.bot.baseAbs.BaseModel;
import uz.pdp.springbootecommerce.bot.enums.UserRole;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor

public class User extends BaseModel {
    private String fullName;
    private String userName;
    private String phoneNumber;
    private String password;
    private UserRole role;
}
