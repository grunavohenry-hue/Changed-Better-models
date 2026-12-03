package com.grunavo.changedbettermodels.mixin;

import com.grunavo.changedbettermodels.client.render.ObjModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.DarkLatexWolfFemaleRenderer;
import net.ltxprogrammer.changed.client.renderer.model.DarkLatexWolfFemaleModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleWolfModel;
import net.ltxprogrammer.changed.entity.beast.DarkLatexWolfFemale;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DarkLatexWolfFemaleRenderer.class, remap = false)
public abstract class LatexEntityRendererMixin extends AdvancedHumanoidRenderer<DarkLatexWolfFemale, DarkLatexWolfFemaleModel, ArmorLatexFemaleWolfModel<DarkLatexWolfFemale>> {

    @Unique
    private static final ResourceLocation CUSTOM_OBJ = new ResourceLocation("changedhdmodels", "models/entity/dark_latex_wolf_female.obj");

    @Unique
    private static final ResourceLocation CUSTOM_TEX = new ResourceLocation("changedhdmodels", "textures/entity/dark_latex_wolf_female.png");

    @Unique
    private static ObjModel cachedModel;

    public LatexEntityRendererMixin(EntityRendererProvider.Context context, DarkLatexWolfFemaleModel model, float shadowRadius) {
        super(context, model, ArmorLatexFemaleWolfModel.MODEL_SET, shadowRadius);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true, remap = true)
    private void onRenderObj(DarkLatexWolfFemale entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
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
