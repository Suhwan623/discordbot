
package com.example.discordbot.event;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import org.springframework.stereotype.Component;

@Component
public class BotReadyListener extends ListenerAdapter {

    @Override
    public void onReady(ReadyEvent event) {
        System.out.println("=================================");
        System.out.println("Discord Bot 접속 성공!");
        System.out.println("봇 이름 : " + event.getJDA().getSelfUser().getName());
        System.out.println("봇 ID : " + event.getJDA().getSelfUser().getId());
        System.out.println("서버 수 : " + event.getJDA().getGuilds().size());
        System.out.println("=================================");

        for (Guild guild : event.getJDA().getGuilds()) {
            var command = Commands.slash("기록", "발로란트 내전 결과를 기록합니다.")
                    .addOption(
                            OptionType.STRING,
                            "date",
                            "내전 날짜 (예: 2026-12-06)",
                            true
                    )
                    .addOption(
                            OptionType.STRING,
                            "game",
                            "게임 이름 (예: 발로란트)",
                            true
                    )
                    .addOption(
                            OptionType.USER,
                            "host",
                            "내전 진행자",
                            true
                    );

            // 1팀 선수 5명
            for (int i = 1; i <= 5; i++) {
                command.addOption(
                        OptionType.STRING,
                        "team1_player" + i,
                        "1팀 " + i + "번 선수 정보: 닉네임#태그 / 최고티어 (시즌) / 현재티어 / 디스코드ID",
                        true
                );
            }

            // 2팀 선수 5명
            for (int i = 1; i <= 5; i++) {
                command.addOption(
                        OptionType.STRING,
                        "team2_player" + i,
                        "2팀 " + i + "번 선수 정보: 닉네임#태그 / 최고티어 (시즌) / 현재티어 / 디스코드ID",
                        true
                );
            }

            command.addOptions(
                    new OptionData(
                            OptionType.STRING,
                            "round1_result",
                            "1판 경기 결과",
                            true
                    )
                            .addChoice("1팀 승", "1팀")
                            .addChoice("2팀 승", "2팀"),

                    new OptionData(
                            OptionType.STRING,
                            "round2_result",
                            "2판 경기 결과",
                            true
                    )
                            .addChoice("1팀 승", "1팀")
                            .addChoice("2팀 승", "2팀"),

                    new OptionData(
                            OptionType.STRING,
                            "winner",
                            "최종 승리팀",
                            true
                    )
                            .addChoice("1팀 승", "1팀")
                            .addChoice("2팀 승", "2팀"),

                    new OptionData(
                            OptionType.USER,
                            "mvp",
                            "MVP",
                            true
                    )
            );

            guild.upsertCommand(command).queue(
                    registered -> System.out.println(
                            guild.getName() + " 서버에 /기록 명령어 등록 완료!"
                    ),
                    error -> System.err.println(
                            "/기록 명령어 등록 실패: " + error.getMessage()
                    )
            );
        }
    }
}
