package tech.allydoes.modules.moderation;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import tech.allydoes.MainManager;

public class Embeds {
    public static MessageEmbed getInformedBannedEmbed(String serverName, String reason) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Banned From " + serverName)
                .setColor(0xFF0000);

        if (!reason.isEmpty()) {
            embedBuilder.setDescription(String.format("Reason: %s", reason.isBlank() ? "No reason provided" : reason));
        }

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getSuccessfullyBannedMemberEmbed(String memberName) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Successfully Banned")
                .setDescription(String.format("``%s`` was successfully banned from the server.", memberName))
                .setColor(0x00FF00);

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getFailedToBanMemberEmbed(String reason) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Failed to Ban member")
                .setDescription(reason)
                .setColor(0xFF0000);

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getInformedKickEmbed(String serverName, String reason) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle(String.format("You've been kicked from %s", serverName))
                .setColor(0xFF0000);

        if (!reason.isBlank()) {
            embedBuilder.setDescription(String.format("Reason: %s", reason.isBlank() ? "No reason provided" : reason));
        }

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getSuccessfullyKickedMemberEmbed(String memberName) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Successfully Kicked")
                .setDescription(String.format("``%s`` was successfully kicked from the server.", memberName))
                .setColor(0x00FF00);

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getFailedToKickMemberEmbed(String reason) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Failed to Kick member")
                .setDescription(reason)
                .setColor(0xFF0000);

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }
}
