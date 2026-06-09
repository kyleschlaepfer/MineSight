package co.autek.minesight.client.config;

import co.autek.minesight.MineSight;
import co.autek.minesight.client.hud.TargetInfoHudAnchor;
import co.autek.minesight.client.mob.MobMarkerStyle;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Persistent client settings for MineSight.
 */
public final class ClientConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("minesight.json");
	private static ClientConfig current = new ClientConfig();

	public boolean enabled = true;
	public boolean outputToActionBar = true;
	public boolean detailedOutput = true;
	public double maxTargetDistance = 32.0D;

	public boolean targetHighlightEnabled = true;
	public float targetHighlightRed = 0.0F;
	public float targetHighlightGreen = 1.0F;
	public float targetHighlightBlue = 1.0F;
	public float targetHighlightAlpha = 1.0F;
	public float targetHighlightLineWidth = 2.0F;
	public boolean targetHighlightPulseEnabled = true;
	public float targetHighlightPulseSpeed = 1.5F;

	public boolean targetInfoHudEnabled = true;
	public TargetInfoHudAnchor targetInfoHudAnchor = TargetInfoHudAnchor.BOTTOM_CENTER;
	public int targetInfoHudXOffset = 0;
	public int targetInfoHudYOffset = -85;
	public float targetInfoHudScale = 0.85F;
	public boolean targetInfoHudShowRegistryId = false;
	public double targetInfoHudBackgroundAlpha = 0.55D;
	public double targetInfoHudBorderAlpha = 0.9D;
	public float targetInfoHudBorderRed = 0.0F;
	public float targetInfoHudBorderGreen = 1.0F;
	public float targetInfoHudBorderBlue = 1.0F;
	public float targetInfoHudTextRed = 1.0F;
	public float targetInfoHudTextGreen = 1.0F;
	public float targetInfoHudTextBlue = 1.0F;
	public int targetInfoHudPadding = 6;
	public boolean targetInfoHudCompactMode = true;
	public boolean targetInfoHudShowDistance = true;

	public boolean autoIdentifyEnabled = false;
	public int autoIdentifyCooldownTicks = 40;
	public double autoIdentifyMinDistanceChange = 0.5D;
	public boolean autoIdentifyIncludeBlocks = true;
	public boolean autoIdentifyIncludeEntities = true;

	public boolean mobAwarenessEnabled = true;
	public double mobAwarenessRadius = 24.0D;
	public double mobAwarenessDangerRadius = 8.0D;
	public int mobAwarenessRingRadius = 56;
	public boolean mobAwarenessShowPassive = true;
	public boolean mobAwarenessShowNeutral = true;
	public boolean mobAwarenessShowHostile = true;
	public int mobAwarenessMaxIndicators = 12;
	public boolean mobAwarenessPulseRedThreats = true;
	public double mobAwarenessAlpha = 0.85D;
	public MobMarkerStyle mobAwarenessMarkerStyle = MobMarkerStyle.CIRCLE;
	public double mobAwarenessMarkerBaseSize = 5.0D;
	public double mobAwarenessMarkerMaxSize = 14.0D;
	public boolean mobAwarenessScaleByDistance = true;
	public boolean mobAwarenessShowRingGuide = true;
	public double mobAwarenessRingGuideAlpha = 0.25D;
	public float mobAwarenessRingGuideRed = 0.8F;
	public float mobAwarenessRingGuideGreen = 0.9F;
	public float mobAwarenessRingGuideBlue = 1.0F;
	public boolean mobAwarenessMarkerBorderEnabled = true;
	public double mobAwarenessMarkerBorderAlpha = 0.9D;
	public boolean mobAwarenessThreatsOnly = false;

	public static ClientConfig get() {
		return current;
	}

	public static Path configPath() {
		return CONFIG_PATH;
	}

	public static void load() {
		ClientConfig loaded = new ClientConfig();
		boolean shouldSave = !Files.exists(CONFIG_PATH);

		if (Files.exists(CONFIG_PATH)) {
			try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
				JsonElement element = JsonParser.parseReader(reader);
				if (!element.isJsonObject()) {
					throw new IllegalStateException("Expected JSON object");
				}

				JsonObject json = element.getAsJsonObject();
				shouldSave = applyJson(json, loaded);
			} catch (Exception exception) {
				MineSight.LOGGER.warn("Failed to load MineSight config from {}. Using defaults.", CONFIG_PATH, exception);
				loaded = new ClientConfig();
				shouldSave = true;
			}
		}

		current = loaded;
		if (shouldSave) {
			save();
		}
	}

	public static void reload() {
		load();
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(current, writer);
			}
		} catch (IOException exception) {
			MineSight.LOGGER.warn("Failed to save MineSight config to {}.", CONFIG_PATH, exception);
		}
	}

	private static boolean applyJson(JsonObject json, ClientConfig config) {
		boolean missingField = false;
		missingField |= setBoolean(json, "enabled", value -> config.enabled = value);
		missingField |= setBoolean(json, "outputToActionBar", value -> config.outputToActionBar = value);
		missingField |= setBoolean(json, "detailedOutput", value -> config.detailedOutput = value);
		missingField |= setDouble(json, "maxTargetDistance", value -> config.maxTargetDistance = value);
		missingField |= setBoolean(json, "targetHighlightEnabled", value -> config.targetHighlightEnabled = value);
		missingField |= setFloat(json, "targetHighlightRed", value -> config.targetHighlightRed = value);
		missingField |= setFloat(json, "targetHighlightGreen", value -> config.targetHighlightGreen = value);
		missingField |= setFloat(json, "targetHighlightBlue", value -> config.targetHighlightBlue = value);
		missingField |= setFloat(json, "targetHighlightAlpha", value -> config.targetHighlightAlpha = value);
		missingField |= setFloat(json, "targetHighlightLineWidth", value -> config.targetHighlightLineWidth = value);
		missingField |= setBoolean(json, "targetHighlightPulseEnabled", value -> config.targetHighlightPulseEnabled = value);
		missingField |= setFloat(json, "targetHighlightPulseSpeed", value -> config.targetHighlightPulseSpeed = value);
		missingField |= setBoolean(json, "targetInfoHudEnabled", value -> config.targetInfoHudEnabled = value);
		missingField |= setTargetInfoHudAnchor(json, "targetInfoHudAnchor", value -> config.targetInfoHudAnchor = value);
		missingField |= setInt(json, "targetInfoHudXOffset", value -> config.targetInfoHudXOffset = value);
		missingField |= setInt(json, "targetInfoHudYOffset", value -> config.targetInfoHudYOffset = value);
		missingField |= setFloat(json, "targetInfoHudScale", value -> config.targetInfoHudScale = value);
		missingField |= setBoolean(json, "targetInfoHudShowRegistryId", value -> config.targetInfoHudShowRegistryId = value);
		missingField |= setDouble(json, "targetInfoHudBackgroundAlpha", value -> config.targetInfoHudBackgroundAlpha = value);
		missingField |= setDouble(json, "targetInfoHudBorderAlpha", value -> config.targetInfoHudBorderAlpha = value);
		missingField |= setFloat(json, "targetInfoHudBorderRed", value -> config.targetInfoHudBorderRed = value);
		missingField |= setFloat(json, "targetInfoHudBorderGreen", value -> config.targetInfoHudBorderGreen = value);
		missingField |= setFloat(json, "targetInfoHudBorderBlue", value -> config.targetInfoHudBorderBlue = value);
		missingField |= setFloat(json, "targetInfoHudTextRed", value -> config.targetInfoHudTextRed = value);
		missingField |= setFloat(json, "targetInfoHudTextGreen", value -> config.targetInfoHudTextGreen = value);
		missingField |= setFloat(json, "targetInfoHudTextBlue", value -> config.targetInfoHudTextBlue = value);
		missingField |= setInt(json, "targetInfoHudPadding", value -> config.targetInfoHudPadding = value);
		missingField |= setBoolean(json, "targetInfoHudCompactMode", value -> config.targetInfoHudCompactMode = value);
		missingField |= setBoolean(json, "targetInfoHudShowDistance", value -> config.targetInfoHudShowDistance = value);
		missingField |= setBoolean(json, "autoIdentifyEnabled", value -> config.autoIdentifyEnabled = value);
		missingField |= setInt(json, "autoIdentifyCooldownTicks", value -> config.autoIdentifyCooldownTicks = value);
		missingField |= setDouble(json, "autoIdentifyMinDistanceChange", value -> config.autoIdentifyMinDistanceChange = value);
		missingField |= setBoolean(json, "autoIdentifyIncludeBlocks", value -> config.autoIdentifyIncludeBlocks = value);
		missingField |= setBoolean(json, "autoIdentifyIncludeEntities", value -> config.autoIdentifyIncludeEntities = value);
		missingField |= setBoolean(json, "mobAwarenessEnabled", value -> config.mobAwarenessEnabled = value);
		missingField |= setDouble(json, "mobAwarenessRadius", value -> config.mobAwarenessRadius = value);
		missingField |= setDouble(json, "mobAwarenessDangerRadius", value -> config.mobAwarenessDangerRadius = value);
		missingField |= setInt(json, "mobAwarenessRingRadius", value -> config.mobAwarenessRingRadius = value);
		missingField |= setBoolean(json, "mobAwarenessShowPassive", value -> config.mobAwarenessShowPassive = value);
		missingField |= setBoolean(json, "mobAwarenessShowNeutral", value -> config.mobAwarenessShowNeutral = value);
		missingField |= setBoolean(json, "mobAwarenessShowHostile", value -> config.mobAwarenessShowHostile = value);
		missingField |= setInt(json, "mobAwarenessMaxIndicators", value -> config.mobAwarenessMaxIndicators = value);
		missingField |= setBoolean(json, "mobAwarenessPulseRedThreats", value -> config.mobAwarenessPulseRedThreats = value);
		missingField |= setDouble(json, "mobAwarenessAlpha", value -> config.mobAwarenessAlpha = value);
		missingField |= setMobMarkerStyle(json, "mobAwarenessMarkerStyle", value -> config.mobAwarenessMarkerStyle = value);
		missingField |= setDouble(json, "mobAwarenessMarkerBaseSize", value -> config.mobAwarenessMarkerBaseSize = value);
		missingField |= setDouble(json, "mobAwarenessMarkerMaxSize", value -> config.mobAwarenessMarkerMaxSize = value);
		missingField |= setBoolean(json, "mobAwarenessScaleByDistance", value -> config.mobAwarenessScaleByDistance = value);
		missingField |= setBoolean(json, "mobAwarenessShowRingGuide", value -> config.mobAwarenessShowRingGuide = value);
		missingField |= setDouble(json, "mobAwarenessRingGuideAlpha", value -> config.mobAwarenessRingGuideAlpha = value);
		missingField |= setFloat(json, "mobAwarenessRingGuideRed", value -> config.mobAwarenessRingGuideRed = value);
		missingField |= setFloat(json, "mobAwarenessRingGuideGreen", value -> config.mobAwarenessRingGuideGreen = value);
		missingField |= setFloat(json, "mobAwarenessRingGuideBlue", value -> config.mobAwarenessRingGuideBlue = value);
		missingField |= setBoolean(json, "mobAwarenessMarkerBorderEnabled", value -> config.mobAwarenessMarkerBorderEnabled = value);
		missingField |= setDouble(json, "mobAwarenessMarkerBorderAlpha", value -> config.mobAwarenessMarkerBorderAlpha = value);
		missingField |= setBoolean(json, "mobAwarenessThreatsOnly", value -> config.mobAwarenessThreatsOnly = value);
		return missingField;
	}

	private static boolean setBoolean(JsonObject json, String key, BooleanSetter setter) {
		if (!json.has(key)) {
			return true;
		}

		setter.set(json.get(key).getAsBoolean());
		return false;
	}

	private static boolean setInt(JsonObject json, String key, IntSetter setter) {
		if (!json.has(key)) {
			return true;
		}

		setter.set(json.get(key).getAsInt());
		return false;
	}

	private static boolean setFloat(JsonObject json, String key, FloatSetter setter) {
		if (!json.has(key)) {
			return true;
		}

		setter.set(json.get(key).getAsFloat());
		return false;
	}

	private static boolean setDouble(JsonObject json, String key, DoubleSetter setter) {
		if (!json.has(key)) {
			return true;
		}

		setter.set(json.get(key).getAsDouble());
		return false;
	}

	private static boolean setMobMarkerStyle(JsonObject json, String key, MobMarkerStyleSetter setter) {
		if (!json.has(key)) {
			return true;
		}

		try {
			setter.set(MobMarkerStyle.valueOf(json.get(key).getAsString()));
			return false;
		} catch (IllegalArgumentException exception) {
			MineSight.LOGGER.warn("Invalid MineSight config value for {}. Using default.", key);
			return true;
		}
	}

	private static boolean setTargetInfoHudAnchor(JsonObject json, String key, TargetInfoHudAnchorSetter setter) {
		if (!json.has(key)) {
			return true;
		}

		try {
			setter.set(TargetInfoHudAnchor.valueOf(json.get(key).getAsString()));
			return false;
		} catch (IllegalArgumentException exception) {
			MineSight.LOGGER.warn("Invalid MineSight config value for {}. Using default.", key);
			return true;
		}
	}

	@FunctionalInterface
	private interface BooleanSetter {
		void set(boolean value);
	}

	@FunctionalInterface
	private interface IntSetter {
		void set(int value);
	}

	@FunctionalInterface
	private interface FloatSetter {
		void set(float value);
	}

	@FunctionalInterface
	private interface DoubleSetter {
		void set(double value);
	}

	@FunctionalInterface
	private interface MobMarkerStyleSetter {
		void set(MobMarkerStyle value);
	}

	@FunctionalInterface
	private interface TargetInfoHudAnchorSetter {
		void set(TargetInfoHudAnchor value);
	}
}
