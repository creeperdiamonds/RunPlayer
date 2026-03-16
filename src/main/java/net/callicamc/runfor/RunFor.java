package net.callicamc.runfor;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

public class RunFor extends JavaPlugin implements CommandExecutor {

    private List<String> blacklist;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.blacklist = getConfig().getStringList("blacklisted-commands");
        if (getCommand("runfor") != null) {
            getCommand("runfor").setExecutor(this);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // 1. Permission Check
        if (!sender.isOp()) {
            sender.sendMessage("§cYou must be OP to use this command.");
            return true;
        }

        // 2. Argument Check
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /runfor <player> <command>");
            return true;
        }

        // 3. Target Check
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return true;
        }

        // 4. Build command string and parse base command
        String fullCommand = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        String baseCmd = fullCommand.toLowerCase().trim().split(" ")[0].replace("/", "");
        
        // Handle namespaced commands (e.g. minecraft:tp -> tp)
        if (baseCmd.contains(":")) {
            baseCmd = baseCmd.split(":")[1];
        }

        // 5. Blacklist Check
        if (blacklist.contains(baseCmd)) {
            String msg = getConfig().getString("block-message", "&c[Security] Command /%cmd% is blacklisted.");
            sender.sendMessage(msg.replace("&", "§").replace("%cmd%", baseCmd));
            return true;
        }

        // 6. Execution via Reflection and Wrapper
        try {
            Field f = Bukkit.getServer().getClass().getDeclaredField("commandMap");
            f.setAccessible(true);
            CommandMap map = (CommandMap) f.get(Bukkit.getServer());

            Command targetCmd = map.getCommand(baseCmd);
            if (targetCmd != null) {
                // Execute using our fixed PermissiveWrapper
                String[] cmdArgs = Arrays.copyOfRange(args, 1, args.length);
                targetCmd.execute(new PermissiveWrapper(target), baseCmd, cmdArgs);
                
                sender.sendMessage("§a[RunPlayer] Successfully forced " + target.getName() + " to run /" + fullCommand);
            } else {
                sender.sendMessage("§cCommand /" + baseCmd + " not found in the server's command map.");
            }
        } catch (Exception e) {
            sender.sendMessage("§cAn internal error occurred: " + e.getMessage());
            getLogger().severe("Error executing forced command: " + e.toString());
        }
        return true;
    }
}
