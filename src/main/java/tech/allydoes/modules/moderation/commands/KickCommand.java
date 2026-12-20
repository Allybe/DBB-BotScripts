package tech.allydoes.modules.moderation.commands;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import tech.allydoes.modules.interfaces.Command;

public class KickCommand implements Command {
    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash("kick", "Kick a server member")
                .addOption(OptionType.USER, "member", "The member to kick", true)
                .setContexts(InteractionContextType.GUILD)
                .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.KICK_MEMBERS));
    }

    @Override
    public void processSlashCommandInteractionEvent(SlashCommandInteractionEvent event) {
        Member guildMember = event.getOption("member").getAsMember();

        Guild guild = event.getGuild();
        if (guildMember == null) {
            // TODO: error embed
            return;
        }

        guild.kick(guildMember)
                .reason("")
                .queue();
    }

    @Override
    public void processButtonInteractionEvent(ButtonInteractionEvent event) {

    }
}
