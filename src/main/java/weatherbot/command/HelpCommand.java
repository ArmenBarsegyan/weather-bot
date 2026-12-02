package weatherbot.command;

import java.util.List;

public class HelpCommand implements CommandHandler {
    private final List<CommandHandler> commands;

    public HelpCommand(List<CommandHandler> commands) {
        this.commands = commands;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getUsage() {
        return "/help";
    }

    @Override
    public String getDescription() {
        return "список команд";
    }

    @Override
    public String handle(long chatId, String arguments) {
        StringBuilder sb = new StringBuilder("Я бот погоды. Умею:\n\n");
        for (CommandHandler command : commands) {
            sb.append(command.getUsage()).append(" - ").append(command.getDescription()).append('\n');
        }
        sb.append(getUsage()).append(" - ").append(getDescription());
        return sb.toString();
    }
}