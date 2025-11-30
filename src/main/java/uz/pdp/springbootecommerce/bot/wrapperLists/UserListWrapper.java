package uz.pdp.springbootecommerce.bot.wrapperLists;


import lombok.*;
import uz.pdp.springbootecommerce.entities.User;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserListWrapper {
    private List<User> categoryList;
}
