package uz.pdp.springbootecommerce.bot.run;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import uz.pdp.springbootecommerce.bot.MainClassBot;

@Component
@Profile("!dev")
public class BotRunner {

    private final MainClassBot mainBot;

    public BotRunner(MainClassBot mainBot) {
        this.mainBot = mainBot;
    }

    @PostConstruct
    public void startBot() {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(mainBot);
            System.out.println("✅ Bot ishga tushdi");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
