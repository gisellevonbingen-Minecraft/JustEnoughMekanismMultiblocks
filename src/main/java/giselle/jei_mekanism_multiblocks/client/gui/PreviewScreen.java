package giselle.jei_mekanism_multiblocks.client.gui;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

import com.mojang.blaze3d.platform.InputConstants;

import giselle.jei_mekanism_multiblocks.client.preview.PreviewLevel;
import giselle.jei_mekanism_multiblocks.client.preview.PreviewMesh;
import giselle.jei_mekanism_multiblocks.client.preview.PreviewRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

public class PreviewScreen extends WidgetScreen
{
	private final PreviewLevel level;
	private final PreviewMesh mesh;

	private ButtonWidget resetButton;
	private IntSliderWithButtons renderHeightSilder;

	private float scale;
	private float rotationY;
	private float rotationX;
	private BlockHitResult hit;

	public PreviewScreen(Component title, PreviewLevel level)
	{
		super(title);

		this.level = level;
		this.mesh = new PreviewMesh(level);
	}

	@Override
	public boolean isPauseScreen()
	{
		return false;
	}

	@Override
	public void removed()
	{
		this.mesh.close();
		super.removed();
	}

	@Override
	protected void init()
	{
		super.init();

		int sliderWidth = 120;
		int widgetHeight = 20;
		int resetWidth = 60;
		int widgetX = (this.width - (resetWidth + 6 + sliderWidth)) / 2;
		int widgetY = this.height - widgetHeight;

		this.resetButton = new ButtonWidget(widgetX, widgetY, resetWidth, widgetHeight, Component.translatable("text.jei_mekanism_multiblocks.reset"));
		this.resetButton.addPressHandler(this::onButtonPress);

		this.renderHeightSilder = new IntSliderWithButtons(widgetX + resetWidth + 3, widgetY, sliderWidth, widgetHeight, "", this.level.getRenderHeight(), 1, this.level.getDimension().getY())
		{
			@Override
			protected void updateMessage()
			{
				this.getSlider().setMessage(Component.translatable("text.jei_mekanism_multiblocks.preview.layers", this.getDisplayValue(), this.getSlider().getMaxValue()));
			}
		};
		this.renderHeightSilder.getSlider().addValueChangeHanlder(this::onRenderHeightChanged);
		this.addRenderableWidget(this.renderHeightSilder);

		this.addRenderableWidget(this.resetButton);

		this.resetView();
	}

	private void resetView()
	{
		Vec3i dimension = this.level.getDimension();
		float scaleByHeight = this.resetButton.getY() / (float) Math.sqrt(dimension.distSqr(BlockPos.ZERO));
		float scaleByWidth = this.width / (float) Math.sqrt(dimension.distSqr(BlockPos.ZERO.above(dimension.getY())));
		this.scale = Math.min(scaleByHeight, scaleByWidth);
		this.rotationY = -22.5F;
		this.rotationX = 22.5F;
		this.renderHeightSilder.getSlider().setValue(this.renderHeightSilder.getSlider().getMaxValue());
	}

	private void onRenderHeightChanged(int renderHeight)
	{
		this.level.setRenderHeight(renderHeight);
	}

	private void onButtonPress(ButtonWidget button)
	{
		if (button == this.resetButton)
		{
			this.resetView();
		}

	}

	@Override
	public void renderForeground(GuiGraphicsExtractor guiGraphics)
	{
		super.renderForeground(guiGraphics);

		this.hit = null;
		int previewHeight = this.resetButton.getY();
		if (this.width <= 0 || previewHeight <= 0 || !Float.isFinite(this.scale) || this.scale <= 0.0F)
		{
			return;
		}

		Vec3i dimension = this.level.getDimension();
		Matrix4fc transform = new Matrix4f().scale(this.scale, -this.scale, -this.scale).rotateX((float) Math.toRadians(this.rotationX)).rotateY((float) Math.toRadians(this.rotationY)).translate(-dimension.getX() * 0.5F, -dimension.getY() * 0.5F, -dimension.getZ() * 0.5F);
		guiGraphics.submitPictureInPictureRenderState(new PreviewRenderer.RenderState(this.mesh, transform, this.width, previewHeight));

		int mouseX = guiGraphics.mouseX();
		int mouseY = guiGraphics.mouseY();
		if (mouseX >= 0 && mouseX < this.width && mouseY >= 0 && mouseY < previewHeight)
		{
			this.hit = this.pickBlock(transform, mouseX, mouseY, previewHeight);
		}
	}

	@Override
	protected void renderTooltip(GuiGraphicsExtractor guiGraphics)
	{
		super.renderTooltip(guiGraphics);

		if (this.hit != null && this.hit.getType() == HitResult.Type.BLOCK)
		{
			BlockPos pos = this.hit.getBlockPos();
			BlockState state = this.level.getBlockState(pos);
			guiGraphics.setTooltipForNextFrame(this.font, new ItemStack(state.getBlock()), guiGraphics.mouseX(), guiGraphics.mouseY());
		}

	}

	private BlockHitResult pickBlock(Matrix4fc transform, int mouseX, int mouseY, int previewHeight)
	{
		Matrix4f inverse = transform.invert(new Matrix4f());
		float x = mouseX - this.width * 0.5F;
		float y = mouseY - previewHeight * 0.5F;
		Vector3f from = inverse.transformPosition(x, y, -previewHeight, new Vector3f());
		Vector3f to = inverse.transformPosition(x, y, previewHeight, new Vector3f());
		return this.level.clip(new ClipContext(new Vec3(from.x, from.y, from.z), new Vec3(to.x, to.y, to.z), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty()));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
	{
		if (super.mouseDragged(event, dragX, dragY))
		{
			return true;
		}

		if (event.isLeftMouse())
		{
			this.rotationX = Math.clamp(this.rotationX + (float) dragY, 0.0F, 90.0F);
			this.rotationY += (float) dragX;
			return true;
		}

		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		if (event.key() == InputConstants.KEY_R)
		{
			this.resetView();
			return true;
		}
		else if (event.isLeft() || event.isDown())
		{
			int delta = event.hasShiftDown() ? SliderWithButtons.SHIFT_DELTA : SliderWithButtons.NORMAL_DELTA;
			this.renderHeightSilder.getSlider().setValue(this.renderHeightSilder.getSlider().getValue() - delta);
			return true;
		}
		else if (event.isRight() || event.isUp())
		{
			int delta = event.hasShiftDown() ? SliderWithButtons.SHIFT_DELTA : SliderWithButtons.NORMAL_DELTA;
			this.renderHeightSilder.getSlider().setValue(this.renderHeightSilder.getSlider().getValue() + delta);
			return true;
		}

		return super.keyPressed(event);
	}

}
