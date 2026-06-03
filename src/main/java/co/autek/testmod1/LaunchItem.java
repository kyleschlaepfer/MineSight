package co.autek.testmod1;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class LaunchItem extends Item {
    public LaunchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.setDeltaMovement(
                    serverPlayer.getDeltaMovement().x,
                    1.2,
                    serverPlayer.getDeltaMovement().z
            );

            serverPlayer.hurtMarked = true;
            serverPlayer.sendSystemMessage(Component.literal("Launch item activated!"));
            serverPlayer.getCooldowns().addCooldown(player.getItemInHand(hand), 40);
        }

        return InteractionResult.SUCCESS;
    }
}