
package com.example.discordbot.event;

import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class RecordingCommandListener extends ListenerAdapter {

    private static final Pattern DISCORD_ID_PATTERN =
            Pattern.compile("\\d{17,20}");

    @Override
    public void onSlashCommandInteraction(
            SlashCommandInteractionEvent event
    ) {
        if (!event.getName().equals("기록")) {
            return;
        }

        try {
            String date = event.getOption("date").getAsString();
            String game = event.getOption("game").getAsString();

            User host = event.getOption("host").getAsUser();
            User mvp = event.getOption("mvp").getAsUser();

            List<String> team1 = getTeamPlayers(event, "team1");
            List<String> team2 = getTeamPlayers(event, "team2");

            String round1Result =
                    event.getOption("round1_result").getAsString();

            String round2Result =
                    event.getOption("round2_result").getAsString();

            String winner =
                    event.getOption("winner").getAsString();

            String message = """
                    # %s %s 내전

                    내전 진행자 : %s

                    **1팀**
                    %s

                    **2팀**
                    %s

                    %s판 %s 승
                    %s판 %s 승

                    승리팀 : %s 승

                    MVP : %s
                    """.formatted(
                    date.replace("-", " "),
                    game,
                    host.getAsMention(),
                    String.join("\n", team1),
                    String.join("\n", team2),
                    1,
                    round1Result,
                    2,
                    round2Result,
                    winner,
                    mvp.getAsMention()
            );

            // 실제 기록 메시지를 현재 채널에 공개
            event.reply(message).queue();

        } catch (IllegalArgumentException e) {
            event.reply("입력 형식이 올바르지 않습니다.\n" + e.getMessage())
                    .setEphemeral(true)
                    .queue();
        }
    }

    private List<String> getTeamPlayers(
            SlashCommandInteractionEvent event,
            String teamName
    ) {
        List<String> players = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String optionName = teamName + "_player" + i;
            String playerInfo = event.getOption(optionName).getAsString();

            players.add(formatPlayer(playerInfo));
        }

        return players;
    }

    private String formatPlayer(String playerInfo) {
        String[] parts = playerInfo.split("/", 4);

        if (parts.length != 4) {
            throw new IllegalArgumentException(
                    "선수 정보는 다음 형식으로 입력해 주세요.\n" +
                            "닉네임#태그 / 최고티어 (시즌) / 현재티어 / 디스코드ID"
            );
        }

        String nickname = parts[0].trim();
        String highestTier = parts[1].trim();
        String currentTier = parts[2].trim();
        String discordId = parts[3].trim();

        // <@123456789012345678> 형식도 허용
        discordId = discordId
                .replace("<@", "")
                .replace(">", "")
                .replace("!", "")
                .trim();

        if (!DISCORD_ID_PATTERN.matcher(discordId).matches()) {
            throw new IllegalArgumentException(
                    "디스코드 ID는 사용자 고유 ID 또는 사용자 멘션으로 입력해 주세요."
            );
        }

        if (nickname.isBlank()
                || highestTier.isBlank()
                || currentTier.isBlank()) {
            throw new IllegalArgumentException(
                    "닉네임, 최고티어, 현재티어를 모두 입력해 주세요."
            );
        }

        return "%s / %s / %s <@%s>".formatted(
                nickname,
                highestTier,
                currentTier,
                discordId
        );
    }
}
