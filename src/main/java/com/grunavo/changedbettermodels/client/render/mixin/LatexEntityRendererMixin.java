package com.grunavo.changedbettermodels.mixin;

import com.grunavo.changedbettermodels.client.render.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.ltxprogrammer.changed.client.renderer.WhiteLatexWolfRenderer;
import net.ltxprogrammer.changed.client.renderer.model.WhiteLatexWolfModel;
import net.ltxprogrammer.changed.entity.beast.WhiteLatexWolf;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WhiteLatexWolfRenderer.class, remap = false)
public abstract class LatexEntityRendererMixin extends MobRenderer<WhiteLatexWolf, WhiteLatexWolfModel> {

    @Unique
    private static final ResourceLocation CUSTOM_OBJ = new ResourceLocation("changedbettermodels", "models/entity/white_latex_wolf.obj");

    @Unique
    private static final ResourceLocation CUSTOM_TEX = new ResourceLocation("changedbettermodels", "textures/entity/white_latex_wolf.png");

    @Unique
    private static ObjModel cachedModel;

    public LatexEntityRendererMixin(EntityRendererProvider.Context context, WhiteLatexWolfModel model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRenderObj(WhiteLatexWolf entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (cachedModel == null) {
            cachedModel = ObjModel.load(CUSTOM_OBJ);
        }

        poseStack.pushPose();

        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - bodyYaw));
        poseStack.scale(1.0F, 1.0F, 1.0F);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(CUSTOM_TEX));

        for (ObjModel.MeshPart part : cachedModel.getAllParts()) {
            part.render(poseStack, consumer, packedLight);
        }

        poseStack.popPose();
        ci.cancel();
    }
}
