package uz.pdp.springbootecommerce.bot.service;

import org.telegram.telegrambots.meta.api.objects.Contact;
import uz.pdp.springbootecommerce.bot.entity.BotUser;
import uz.pdp.springbootecommerce.bot.entity.User;
import uz.pdp.springbootecommerce.bot.enums.UserRole;
import uz.pdp.springbootecommerce.bot.wrapperLists.BotUsersListWrapper;

import java.util.UUID;

import static uz.pdp.springbootecommerce.bot.db.Lists.BOT_USERS;
import static uz.pdp.springbootecommerce.bot.util.FileUtil.writeToXml;

public class UserServiceBot {
    private final UserService userService = new UserService();
    private static final String PATH_NAME = "botRecurse/botUsers.xml";


    public void add(Contact contact, String userName, UserRole role, Long chatId) {
        String fullName = contact.getFirstName() != null ? contact.getFirstName() : " " + contact.getLastName() != null ? contact.getLastName() : " ";
        User user = userService.addBotUser(new User(fullName, userName, contact.getPhoneNumber(), "", role));
        if (user != null) {
            BotUser u = new BotUser(contact.getPhoneNumber(), fullName, chatId, contact.getUserId(), user.getId());
            BOT_USERS.add(u);
            saveToFile();
        }
    }

    public UUID getUserIdByTgUser(Long userId) {
        BotUser user = BOT_USERS.stream()
                .filter(botUser -> botUser.getUserId().equals(userId))
                .findFirst().orElse(null);
        if (user == null) {
            return null;
        }
        return user.getUserBaseId();
    }

    public boolean isUseBefore(Long userId) {
        return BOT_USERS.stream()
                .anyMatch(botUser -> botUser.getUserId().equals(userId));
    }

    public void saveToFile() {
        writeToXml(PATH_NAME, new BotUsersListWrapper(BOT_USERS));
    }
}
