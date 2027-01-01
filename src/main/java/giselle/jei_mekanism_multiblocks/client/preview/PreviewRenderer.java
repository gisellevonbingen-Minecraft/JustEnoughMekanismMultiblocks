package giselle.jei_mekanism_multiblocks.client.preview;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4fc;

import com.mojang.blaze3d.vertex.PoseStack;

import giselle.jei_mekanism_multiblocks.common.JEI_MekanismMultiblocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

public class PreviewRenderer extends PictureInPictureRenderer<PreviewRenderer.RenderState>
{
	private RenderState lastState;

	@Override
	public Class<RenderState> getRenderStateClass()
	{
		return RenderState.class;
	}

	@Override
	protected String getTextureLabel()
	{
		return JEI_MekanismMultiblocks.rl("preview_renderer").toString();
	}

	@Override
	protected float getTranslateY(int height, int guiScale)
	{
		return height * 0.5F;
	}

	@Override
	protected boolean textureIsReadyToBlit(RenderState state)
	{
		return state.equals(this.lastState) && state.mesh().isCurrent(Minecraft.getInstance().getModelManager().getBlockStateModelSet());
	}

	@Override
	protected void renderToTexture(RenderState state, PoseStack pose, SubmitNodeCollector collector)
	{
		Minecraft minecraft = Minecraft.getInstance();
		float pixelHeight = state.y1() * (float) minecraft.gameRenderer.gameRenderState().windowRenderState.guiScale;
		pose.scale(1.0F, 1.0F, 1.0F / Math.max(1.0F, pixelHeight / 1000.0F));
		pose.mulPose(state.transform());
		state.mesh().submit(pose, collector, minecraft.getModelManager().getBlockStateModelSet());
		this.lastState = state;
	}

	public record RenderState(PreviewMesh mesh, Matrix4fc transform, int x1, int y1) implements PictureInPictureRenderState
	{
		@Override
		public int x0()
		{
			return 0;
		}

		@Override
		public int y0()
		{
			return 0;
		}

		@Override
		public float scale()
		{
			return 1.0F;
		}

		@Override
		public @Nullable ScreenRectangle scissorArea()
		{
			return null;
		}

		@Override
		public ScreenRectangle bounds()
		{
			return new ScreenRectangle(0, 0, this.x1, this.y1);
		}

	}

}
