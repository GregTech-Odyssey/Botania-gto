package vazkii.botania.extrabotany.client.core.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import vazkii.botania.extrabotany.common.proxy.Proxy;

public class ClientProxy extends vazkii.botania.client.core.proxy.ClientProxy implements Proxy {

	@Override
	public void displayClientMessage(Component chatComponent, boolean actionBar) {
		if (Minecraft.getInstance().player != null) {
			Minecraft.getInstance().player.displayClientMessage(chatComponent, actionBar);
		}
	}
}
