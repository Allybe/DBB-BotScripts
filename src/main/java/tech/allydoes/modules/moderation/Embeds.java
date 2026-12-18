package tech.allydoes.modules.moderation;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.MessageEmbed;
import tech.allydoes.MainManager;

public class Embeds {
    public static MessageEmbed getBannedEmbed(String serverName, String reason) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Banned From " + serverName)
                .setDescription("You have been banned from the server.")
                .setColor(0xFF0000);

        if (!reason.isEmpty()) {
            embedBuilder.addField("Reason", reason, false);
        }

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getSuccessfullyBannedUser() {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Successfully Banned")
                .setDescription("The user has been successfully banned from the server.")
                .setColor(0x00FF00);

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }

    public static MessageEmbed getFailedToBanUser(String reason) {
        EmbedBuilder embedBuilder = new EmbedBuilder()
                .setTitle("Failed to Ban User")
                .setDescription(reason)
                .setColor(0xFF0000);

        if (MainManager.getConfig().displayPromo()) {
            embedBuilder.setFooter(MainManager.getPromoText());
        }

        return embedBuilder.build();
    }
}
