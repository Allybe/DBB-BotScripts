package tech.allydoes.modules.moderation.commands;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.exceptions.HierarchyException;
import net.dv8tion.jda.api.exceptions.InsufficientPermissionException;
import net.dv8tion.jda.api.interactions.InteractionContextType;
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import net.dv8tion.jda.api.requests.restaction.AuditableRestAction;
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
            event.replyEmbeds(Embeds.getFailedToBanMemberEmbed("Member not found")).setEphemeral(true).queue();
            return;
        }

        event.deferReply().queue();
        Guild guild = event.getGuild();
        if (guild == null) return;

        User user = guildMember.getUser();

        AuditableRestAction<Void> banAction;
        try {
            banAction = guild.ban(guildMember, 7, TimeUnit.DAYS).reason(reasonString);
        } catch (InsufficientPermissionException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToBanMemberEmbed("The bot has insufficient permissions to ban this member.")).queue();
            return;
        } catch (HierarchyException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToBanMemberEmbed("The bot's role is lower (or on the same level) than the member's role.")).queue();
            return;
        } catch (Exception e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToBanMemberEmbed("An unexpected error occurred while banning the member.")).queue();
            return;
        }

        Runnable ban = () -> banAction.queue(
                success -> event.getHook().sendMessageEmbeds(Embeds.getSuccessfullyBannedMemberEmbed(guildMember.getEffectiveName())).queue(),
                failure -> event.getHook().sendMessageEmbeds(Embeds.getFailedToBanMemberEmbed(getBanFailureMessage(failure))).queue()
        );

        user.openPrivateChannel()
                .flatMap(channel -> channel.sendMessageEmbeds(Embeds.getInformedBannedEmbed(guild.getName(), reasonString)))
                .queue(message -> ban.run(), dmFailure -> ban.run());
    }

    private static String getBanFailureMessage(Throwable failure) {
        if (failure instanceof ErrorResponseException e) {
            return switch (e.getErrorResponse()) {
                case UNKNOWN_USER -> "That user does not exist.";
                case MISSING_PERMISSIONS -> "Discord rejected the ban: the bot is missing permissions or its role is too low.";
                default -> "Discord returned an error: " + e.getMeaning();
            };
        }
        return "An unexpected error occurred while banning the member.";
    }

    @Override
    public void processButtonInteractionEvent(ButtonInteractionEvent event) {

    }
}
