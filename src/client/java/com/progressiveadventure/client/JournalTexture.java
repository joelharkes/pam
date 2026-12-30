package com.progressiveadventure.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/** A texture the journal paints itself, pixel by pixel. Made like vanilla's map textures (MapTextureManager). */
public final class JournalTexture implements AutoCloseable {
	private static final int USAGE = GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING;

	private final Identifier location;
	private final NativeImage pixels;
	private final TextureResources resources;

	public JournalTexture(Identifier location, int width, int height) {
		this.location = location;
		this.pixels = new NativeImage(width, height, true);
		GpuDevice device = RenderSystem.getDevice();
		GpuTexture texture = device.createTexture(location::toString, USAGE, GpuFormat.RGBA8_UNORM, width, height, 1, 1);
		this.resources = new TextureResources(texture, device.createTextureView(texture), RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
		Minecraft.getInstance().getTextureManager().registerProvider(location, new ExternalTextureProvider(resources));
	}

	/** Paint on this, then {@link #upload}. */
	public NativeImage pixels() {
		return pixels;
	}

	public void upload() {
		pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), resources.texture());
	}

	@Override
	public void close() {
		Minecraft.getInstance().getTextureManager().release(location);
		resources.close();
		pixels.close();
	}
}
