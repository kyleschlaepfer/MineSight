package co.autek.minesight.client.mixin;

import co.autek.minesight.client.gui.MineSightSettingsScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
	protected OptionsScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void minesight$addOptionsButton(CallbackInfo info) {
		addRenderableWidget(Button.builder(
						Component.translatable("minesight.button.settings"),
						button -> this.minecraft.setScreen(new MineSightSettingsScreen((Screen) (Object) this))
				)
				.bounds(Math.max(4, this.width - 110), 8, 100, 20)
				.build());
	}
}
