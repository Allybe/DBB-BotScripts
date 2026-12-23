package tech.allydoes.modules.moderation.commands;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.exceptions.DetachedEntityException;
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
            event.replyEmbeds(Embeds.getFailedToKickMemberEmbed("Member not found")).queue();
            return;
        }

        event.deferReply().setEphemeral(true).queue();

        User user = guildMember.getUser();
        AuditableRestAction<Void> kickAction;
        try {
            kickAction = guild.kick(guildMember).reason(reason);
        } catch (InsufficientPermissionException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToKickMemberEmbed("The bot does not have the Kick Members permission.")).queue();
            return;
        } catch (HierarchyException e) {
            String message = guildMember.isOwner()
                    ? "The server owner cannot be kicked."
                    : "The bot's highest role is lower than (or equal to) this member's highest role.";
            event.getHook().sendMessageEmbeds(Embeds.getFailedToKickMemberEmbed(message)).queue();
            return;
        } catch (DetachedEntityException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToKickMemberEmbed("The bot is not a member of this server, so it cannot kick members here.")).queue();
            return;
        } catch (IllegalArgumentException e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToKickMemberEmbed("Invalid kick request: " + e.getMessage())).queue();
            return;
        } catch (Exception e) {
            event.getHook().sendMessageEmbeds(Embeds.getFailedToKickMemberEmbed("An unexpected error occurred while kicking the member.")).queue();
            return;
        }

        Runnable kick = () -> kickAction.queue(
                success -> event.getHook().sendMessageEmbeds(Embeds.getSuccessfullyKickedMemberEmbed(user.getEffectiveName())).queue(),
                failure -> event.getHook().sendMessageEmbeds(Embeds.getFailedToKickMemberEmbed(getKickFailureMessage(failure))).queue()
        );

        user.openPrivateChannel()
                .flatMap(channel -> channel.sendMessageEmbeds(Embeds.getInformedKickEmbed(guild.getName(), reason)))
                .queue(message -> kick.run(), dmFailure -> kick.run());
    }

    private static String getKickFailureMessage(Throwable failure) {
        if (failure instanceof ErrorResponseException e) {
            return switch (e.getErrorResponse()) {
                case UNKNOWN_MEMBER -> "That member is no longer in the server.";
                case UNKNOWN_USER -> "That user does not exist.";
                case MISSING_PERMISSIONS ->
                        "Discord rejected the kick: the bot is missing permissions or its role is too low.";
                default -> "Discord returned an error: " + e.getMeaning();
            };
        }
        return "An unexpected error occurred while kicking the member.";
    }

    @Override
    public void processButtonInteractionEvent(ButtonInteractionEvent event) {

    }
}
