package uz.pdp.springbootecommerce.bot.wrapperLists;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uz.pdp.springbootecommerce.bot.entity.BotUser;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BotUsersListWrapper {
    private List<BotUser> categoryList;
}
