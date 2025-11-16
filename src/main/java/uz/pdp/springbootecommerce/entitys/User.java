package uz.pdp.springbootecommerce.entitys;

import jakarta.persistence.*;
import lombok.*;
import uz.pdp.springbootecommerce.entitys.base.BaseEntity;

import java.util.List;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User extends BaseEntity {
    private String firstName;
    private String lastName;
    private String email;
    private String password;

    @ManyToMany(fetch = FetchType.EAGER)
    private List<Role> roles;
}
