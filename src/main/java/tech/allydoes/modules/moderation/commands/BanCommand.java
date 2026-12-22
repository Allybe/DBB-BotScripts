package tech.allydoes.modules.moderation.commands;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.exceptions.HierarchyException;
import net.dv8tion.jda.api.exceptions.InsufficientPermissionException;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import tech.allydoes.modules.interfaces.Command;
import tech.allydoes.modules.moderation.Embeds;

import java.util.concurrent.TimeUnit;

public class BanCommand implements Command {
    @Override
    public SlashCommandData getCommandData() {
        return Commands.slash("ban", "Ban a user from the server.")
                .addOption(OptionType.USER, "member", "The user to ban.", true)
                .addOption(OptionType.STRING, "reason", "The reason for the ban.", false)
                .setContexts(InteractionContextType.GUILD)
                .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.BAN_MEMBERS));
    }

    @Override
    public void processSlashCommandInteractionEvent(SlashCommandInteractionEvent event) {
        Member guildMember = event.getOption("member").getAsMember();
        String reasonString = event.getOption("reason") == null ? "" : event.getOption("reason").getAsString();
        if (guildMember == null) {
            event.replyEmbeds(Embeds.getFailedToBanUser("User not found")).setEphemeral(true).queue();
            return;
        }

        event.deferReply().queue();
        Guild guild = event.getGuild();
        if (guild == null) return;

        User user = guildMember.getUser();
        if (user.hasPrivateChannel()) {
            user.openPrivateChannel().queue(channel -> {
                channel.sendMessageEmbeds(Embeds.getBannedEmbed(guild.getName(), reasonString)).queue();
            });
        }

        try {
            guild.ban(guildMember, 7, TimeUnit.DAYS)
                    .reason(reasonString)
                    .queue();

            event.getHook().sendMessageEmbeds(Embeds.getSuccessfullyBannedUser()).queue();
        } catch (InsufficientPermissionException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToBanUser("The bot has insufficient permissions to ban this member.")).queue();
        } catch (HierarchyException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToBanUser("The bot's role is lower (or on the same level) than the member's role.")).queue();
        } catch (Exception e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToBanUser("An unexpected error occurred while banning the member.")).queue();
        }
    }

    @Override
    public void processButtonInteractionEvent(ButtonInteractionEvent event) {

    }
}
