package tech.allydoes.modules.moderation;

import tech.allydoes.modules.interfaces.Command;
import tech.allydoes.modules.interfaces.Module;
import tech.allydoes.modules.moderation.commands.*;

public class ModerationModule implements Module {
    private final Command[] commands;
    public ModerationModule() {
        this.commands = new Command[] {
                new BanCommand(),
                new KickCommand()
        };
    }

    @Override
    public String getName() {
        return "Moderation";
    }

    @Override
    public Command[] getCommands() {
        return commands;
    }
}
