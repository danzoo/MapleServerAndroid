package client.command.commands.gm3;

import client.Character;
import client.Client;
import client.SkinColor;
import client.Stat;
import client.command.Command;

public class SkinCommand extends Command {
    {
        setDescription("Change skin color of a player.");
    }

    @Override
    public void execute(Client c, String[] params) {
        Character player = c.getPlayer();
        if (params.length < 1) {
            player.yellowMessage("Syntax: !skin [<playername>] <skincolorid>");
            return;
        }

        try {
            if (params.length == 1) {
                int id = Integer.parseInt(params[0]);
                SkinColor skinColor = SkinColor.getById(id);
                if (skinColor == null) {
                    player.yellowMessage("Skin id '" + params[0] + "' does not exist.");
                    return;
                }

                player.setSkinColor(skinColor);
                player.updateSingleStat(Stat.SKIN, id);
                player.equipChanged();
            } else {
                int id = Integer.parseInt(params[1]);
                SkinColor skinColor = SkinColor.getById(id);
                if (skinColor == null) {
                    player.yellowMessage("Skin id '" + params[1] + "' does not exist.");
                    return;
                }

                Character victim = c.getChannelServer().getPlayerStorage().getCharacterByName(params[0]);
                if (victim != null) {
                    victim.setSkinColor(skinColor);
                    victim.updateSingleStat(Stat.SKIN, id);
                    victim.equipChanged();
                } else {
                    player.yellowMessage("Player '" + params[0] + "' has not been found on this channel.");
                }
            }
        } catch (NumberFormatException e) {
        }
    }
}
