package giselle.jei_mekanism_multiblocks.client.preview;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4fc;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PreviewMesh implements AutoCloseable
{
	private final PreviewLevel level;
	private final Map<ChunkSectionLayer, List<PreviewQuad>> layers = new EnumMap<>(ChunkSectionLayer.class);
	private BlockStateModelSet compiledModels;
	private int compiledHeight = -1;

	public PreviewMesh(PreviewLevel level)
	{
		this.level = level;
	}

	public boolean isCurrent(BlockStateModelSet models)
	{
		return this.compiledModels == models && this.compiledHeight == this.level.getRenderHeight();
	}

	public void submit(PoseStack pose, SubmitNodeCollector collector, BlockStateModelSet models)
	{
		if (!this.isCurrent(models))
		{
			this.compile(models);
		}

		for (var layer : this.layers.entrySet())
		{
			List<PreviewQuad> quads = layer.getValue();

			if (layer.getKey() == ChunkSectionLayer.TRANSLUCENT)
			{
				Matrix4fc transform = pose.last().pose();
				quads.sort(Comparator.comparingDouble(quad -> quad.viewDepth(transform)));
			}

			RenderType renderType = switch (layer.getKey())
			{
				case SOLID -> RenderTypes.solidMovingBlock();
				case CUTOUT -> RenderTypes.cutoutMovingBlock();
				case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
			};

			collector.submitCustomGeometry(pose, renderType, (blockPose, vertices) ->
			{
				PoseStack.Pose quadPose = blockPose.copy();

				for (PreviewQuad quad : quads)
				{
					quad.draw(blockPose, quadPose, vertices);
				}

			});
		}

	}

	private void compile(BlockStateModelSet models)
	{
		this.close();
		int height = this.level.getRenderHeight();
		ModelBlockRenderer renderer = new ModelBlockRenderer(true, true, Minecraft.getInstance().getBlockColors());

		for (var block : this.level.getBlockStates().entrySet())
		{
			BlockPos pos = block.getKey();

			if (pos.getY() >= height)
			{
				continue;
			}

			BlockState state = block.getValue();
			renderer.tesselateBlock(this::addQuad, pos.getX(), pos.getY(), pos.getZ(), this.level, pos, state, models.get(state), state.getSeed(pos));
		}

		this.compiledHeight = height;
		this.compiledModels = models;
	}

	private void addQuad(float x, float y, float z, BakedQuad quad, QuadInstance lighting)
	{
		QuadInstance copy = new QuadInstance();
		copy.setColor(lighting.getColor());
		copy.setOverlayCoords(lighting.overlayCoords());

		for (int vertex = 0; vertex < 4; vertex++)
		{
			copy.setBrightness(vertex, lighting.getBrightness(vertex));
			copy.setLightCoords(vertex, lighting.getLightCoords(vertex));
		}

		Vector3f center = new Vector3f(quad.position0()).add(quad.position1()).add(quad.position2()).add(quad.position3()).mul(0.25F).add(x, y, z);
		this.layers.computeIfAbsent(quad.materialInfo().layer(), _ -> new ArrayList<>()).add(new PreviewQuad(x, y, z, quad, copy, center));
	}

	@Override
	public void close()
	{
		this.layers.clear();
		this.compiledModels = null;
		this.compiledHeight = -1;
	}

	private record PreviewQuad(float x, float y, float z, BakedQuad quad, QuadInstance lighting, Vector3f center)
	{
		private float viewDepth(Matrix4fc transform)
		{
			return transform.m02() * this.center.x + transform.m12() * this.center.y + transform.m22() * this.center.z + transform.m32();
		}

		private void draw(PoseStack.Pose blockPose, PoseStack.Pose quadPose, VertexConsumer vertices)
		{
			quadPose.pose().set(blockPose.pose()).translate(this.x, this.y, this.z);
			vertices.putBakedQuad(quadPose, this.quad, this.lighting);
		}

	}

}
