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
import net.neoforged.neoforge.client.gui.modlist.ImageResource;
import net.neoforged.neoforge.client.gui.modlist.ModDisplayInfo;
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


	public static ImageData createIcon(Mod mod, ModDisplayInfo displayInfo, boolean small) {

			ImageResource imageResource;
			if (NeoforgeIconHandler.modResourceIconCache.containsKey(mod.getId())) {
				imageResource = NeoforgeIconHandler.modResourceIconCache.get(mod.getId());
			} else {
				imageResource = small ? displayInfo.icon() : displayInfo.banner();
			}
			String type = small ? "icon" : "banner";
			IoSupplier<InputStream> resource = null;
			if (imageResource != null) {
				resource = imageResource.get(Minecraft.getInstance().getResourceManager());
			}

			boolean unknown = false;
			if (resource == null) {
				resource = (mod instanceof NeoforgeDummyParentMod ? UNKNOWN_PARENT : UNKNOWN)
						.get(Minecraft.getInstance().getResourceManager());
				unknown = true;
			}


			NativeImage image;
			try (InputStream imageStream = resource.get()) {
				image = NativeImage.read(imageStream);
			} catch (IOException e) {
				LOGGER.warn("Failed to load {} resource {} for mod ID {}", type, imageResource, mod.getId());
				if (unknown) {
					return null;
				}
				unknown = true;
				IoSupplier<InputStream> fallback = (mod instanceof NeoforgeDummyParentMod ? UNKNOWN_PARENT : UNKNOWN)
						.get(Minecraft.getInstance().getResourceManager());
				try (InputStream imageStream = fallback.get()) {
					image = NativeImage.read(imageStream);
				} catch (IOException fallbackException) {
					LOGGER.warn("Failed to load fallback {} resource for mod ID {}", type, mod.getId(), fallbackException);
					return null;
				}
			}

			final TextureManager textureManager = Minecraft.getInstance().getTextureManager();
			final Identifier sprite = Identifier.fromNamespaceAndPath(ModMenu.MOD_ID, "mod/" + type + "/" + mod.getId());
			textureManager.register(sprite, new DynamicTexture(sprite::toString, image));
			return new ImageData(sprite, image.getWidth(), image.getHeight(), unknown);
	}
}
