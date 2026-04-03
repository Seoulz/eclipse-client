package dev.eclipse.command;

public abstract class Command {

    private final String name;
    private final String[] aliases;
    private final String syntax;

    protected Command(String name, String[] aliases, String syntax) {
        this.name = name;
        this.aliases = aliases != null ? aliases : new String[0];
        this.syntax = syntax;
    }

    public abstract void execute(String[] args);

    public String getName() {
        return name;
    }

    public String[] getAliases() {
        return aliases;
    }

    public String getSyntax() {
        return syntax;
    }
}
