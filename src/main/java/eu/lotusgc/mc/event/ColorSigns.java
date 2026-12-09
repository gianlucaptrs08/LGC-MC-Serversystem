package eu.lotusgc.mc.event;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.SignChangeEvent;
import eu.lotusgc.mc.misc.TextUtils;

public class ColorSigns implements Listener{
	
	@EventHandler
	public void onSignChange(SignChangeEvent event) {
		Player player = event.getPlayer();
		if(player.hasPermission("lgc.colorSigns")) {
			for(int i = 0; i <= 3; i++) {
				String line = TextUtils.toLegacy(event.line(i));
				event.line(i, TextUtils.toComponent(TextUtils.translateColors('&', line)));
			}
		}
	}

}
