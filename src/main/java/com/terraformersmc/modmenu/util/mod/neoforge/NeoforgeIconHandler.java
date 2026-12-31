package com.terraformersmc.modmenu.util.mod.neoforge;

import com.mojang.blaze3d.platform.NativeImage;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.util.ImageData;
import com.terraformersmc.modmenu.util.mod.Mod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.client.gui.modlist.ImageResource;
import net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class NeoforgeIconHandler {
	private static final Logger LOGGER = LoggerFactory.getLogger("Mod Menu | NeoforgeIconHandler");

	public static final Map<String, ImageResource> modResourceIconCache = new HashMap<>();
	public static final ImageResource UNKNOWN = ImageResource.packAsset(
			Identifier.fromNamespaceAndPath(ModMenu.NAMESPACE, "unknown_icon.png"));
	public static final ImageResource UNKNOWN_PARENT = ImageResource.packAsset(
			Identifier.fromNamespaceAndPath(ModMenu.NAMESPACE, "unknown_parent.png"));


	public static @Nullable ImageData createIcon(Mod mod, ModDisplayInfo displayInfo, boolean small) {
		ImageResource imageResource;
		if (NeoforgeIconHandler.modResourceIconCache.containsKey(mod.getId())) {
			imageResource = NeoforgeIconHandler.modResourceIconCache.get(mod.getId());
		} else {
			imageResource = displayInfo != null ? (small ? displayInfo.icon() : displayInfo.banner()) : null;
		}
		String type = small ? "icon" : "banner";
		ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();

		NativeImage image = loadNativeImage(imageResource, resourceManager, type, mod.getId());
		boolean unknown = false;
		if (image == null) {
			ImageResource fallback = mod instanceof NeoforgeDummyParentMod ? UNKNOWN_PARENT : UNKNOWN;
			image = loadNativeImage(fallback, resourceManager, type, mod.getId());
			if (image == null) {
				return null;
			}
			unknown = true;
		}

		final TextureManager textureManager = Minecraft.getInstance().getTextureManager();
		final Identifier sprite = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "mod/" + type + "/" + mod.getId());
		textureManager.register(sprite, new DynamicTexture(sprite::toString, image));
		return new ImageData(sprite, image.getWidth(), image.getHeight(), unknown);
	}

	private static @Nullable NativeImage loadNativeImage(
			@Nullable ImageResource imageResource,
			@Nullable ResourceManager resourceManager,
			String type,
			String modId
	) {
		if (imageResource == null || resourceManager == null) {
			return null;
		}
		IoSupplier<InputStream> resource = imageResource.get(resourceManager);
		if (resource == null) {
			return null;
		}
		try (InputStream imageStream = resource.get()) {
			if (imageStream == null) {
				LOGGER.warn("Failed to load {} resource {} for mod ID {}", type, imageResource, modId);
				return null;
			}
			return NativeImage.read(imageStream);
		} catch (IOException e) {
			LOGGER.warn("Failed to load {} resource {} for mod ID {}", type, imageResource, modId, e);
			return null;
		}
	}
}
