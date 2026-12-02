package weatherbot.command;

public class StartCommand implements CommandHandler {
    private final HelpCommand helpCommand;

    public StartCommand(HelpCommand helpCommand) {
        this.helpCommand = helpCommand;
    }

    @Override
    public String getName() {
        return "start";
    }

    @Override
    public String getUsage() {
        return "/start";
    }

    @Override
    public String getDescription() {
        return "приветствие";
    }

    @Override
    public String handle(long chatId, String arguments) {
        return "Привет!\n" + helpCommand.handle(chatId, arguments);
    }
}