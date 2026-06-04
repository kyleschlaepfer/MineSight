package co.autek.minesight.client.item;

import co.autek.minesight.client.config.ClientConfig;
import co.autek.minesight.client.output.MineSightOutput;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ItemDescriber {
	private ItemDescriber() {
	}

	public static void describeHeldItem() {
		Minecraft client = Minecraft.getInstance();
		if (client == null || client.player == null || client.level == null) {
			return;
		}

		ItemStack stack = client.player.getMainHandItem();
		if (stack.isEmpty()) {
			MineSightOutput.sendMessage("Held item: Empty hand.");
			return;
		}

		String name = stack.getHoverName().getString();
		if (!ClientConfig.get().detailedOutput) {
			MineSightOutput.sendMessage("Held item: " + name + ", count " + stack.getCount() + ".");
			return;
		}

		StringBuilder message = new StringBuilder("Held item: ")
				.append(name)
				.append(", count ")
				.append(stack.getCount());

		if (stack.isDamageableItem()) {
			int maxDurability = stack.getMaxDamage();
			int remainingDurability = maxDurability - stack.getDamageValue();
			message.append(", durability ")
					.append(remainingDurability)
					.append(" / ")
					.append(maxDurability);
		}

		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		message.append(", id ").append(id).append(".");

		MineSightOutput.sendMessage(message.toString());
	}
}
