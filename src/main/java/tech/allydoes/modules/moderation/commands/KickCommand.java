package tech.allydoes.modules.moderation.commands;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import tech.allydoes.modules.interfaces.Command;
import tech.allydoes.modules.moderation.Embeds;

public class KickCommand implements Command {
    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash("kick", "Kick a server member")
                .addOption(OptionType.USER, "member", "The member to kick", true)
                .addOption(OptionType.STRING, "reason", "Reason for kick", false)
                .setContexts(InteractionContextType.GUILD)
                .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.KICK_MEMBERS));
    }

    @Override
    public void processSlashCommandInteractionEvent(SlashCommandInteractionEvent event) {
        Member guildMember = event.getOption("member").getAsMember();
        String reason = event.getOption("reason") == null ? "" : event.getOption("reason").getAsString();

        Guild guild = event.getGuild();
        if (guild == null || guildMember == null) {
            // TODO: error embed
            return;
        }

        event.deferReply().setEphemeral(true).queue();

        User user = guildMember.getUser();
        if (user.hasPrivateChannel()) {
            user.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds().queue();
            });
        }

        guild.kick(guildMember)
                .reason(reason)
                .queue();

        event.getHook().sendMessageEmbeds().queue();
    }

    @Override
    public void processButtonInteractionEvent(ButtonInteractionEvent event) {

    }
}
