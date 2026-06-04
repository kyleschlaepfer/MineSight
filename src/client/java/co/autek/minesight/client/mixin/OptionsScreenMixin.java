package co.autek.minesight.client.mixin;

import co.autek.minesight.client.gui.MineSightSettingsScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin extends Screen {
	protected OptionsScreenMixin(Component title) {
		super(title);
	}

	@Inject(
			method = "init",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;",
					ordinal = 8
			),
			locals = LocalCapture.CAPTURE_FAILHARD
	)
	private void minesight$addOptionsButton(CallbackInfo info, LinearLayout headerLayout, LinearLayout topRowLayout, GridLayout optionsGrid, GridLayout.RowHelper rowHelper) {
		rowHelper.addChild(SpacerElement.width(Button.DEFAULT_WIDTH));
		rowHelper.addChild(Button.builder(
						Component.translatable("minesight.button.settings"),
						button -> this.minecraft.setScreen(new MineSightSettingsScreen((Screen) (Object) this))
				)
				.build());
	}
}
