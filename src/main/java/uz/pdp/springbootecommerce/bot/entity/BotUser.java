package uz.pdp.springbootecommerce.bot.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@ToString
@Entity
public class BotUser {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(nullable = false)
    private Long id;

    private String phoneNumber;
    private String fullName;
    private Long chatId;
    private Long userId;
    private UUID userBaseId;
    private boolean isActive = true;
}
