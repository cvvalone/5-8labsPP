
package org.example.credit.menu;

import org.example.credit.command.Command;
import java.util.LinkedHashMap;
import java.util.Map;

public class MenuInvoker {
    private final Map<Integer, Command> commands = new LinkedHashMap<>();
    public void register(int option, Command cmd) { commands.put(option, cmd); }
    public void run(int option) {
        Command cmd = commands.get(option);
        if (cmd != null) cmd.execute();
        else System.out.println("Невірний пункт меню");
    }
}
