
package com.example.discordbot.config;

import com.example.discordbot.event.BotReadyListener;
import com.example.discordbot.event.RecordingCommandListener;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DiscordConfig {

    @Value("${discord.bot.token}")
    private String botToken;

    @Bean(destroyMethod = "shutdown")
    public JDA jda(
            BotReadyListener botReadyListener,
            RecordingCommandListener recordingCommandListener
    ) {
        return JDABuilder.createDefault(botToken)
                .addEventListeners(
                        botReadyListener,
                        recordingCommandListener
                )
                .build();
    }
}
