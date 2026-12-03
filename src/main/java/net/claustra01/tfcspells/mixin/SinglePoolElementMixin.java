package net.claustra01.tfcspells.mixin;

import net.claustra01.tfcspells.conversion.StructureMaterialProcessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SinglePoolElement.class)
public abstract class SinglePoolElementMixin {
    @Inject(method = "getSettings", at = @At("RETURN"))
    private void tfcspells$addMaterialProcessor(
            Rotation rotation,
            BoundingBox boundingBox,
            LiquidSettings liquidSettings,
            boolean keepJigsaws,
            CallbackInfoReturnable<StructurePlaceSettings> callback) {
        callback.getReturnValue().addProcessor(StructureMaterialProcessor.INSTANCE);
    }
}
