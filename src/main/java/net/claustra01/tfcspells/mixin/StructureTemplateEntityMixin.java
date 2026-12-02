package net.claustra01.tfcspells.mixin;

import java.util.Optional;

import net.claustra01.tfcspells.structure.display.DisplayEquipmentPlacement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StructureTemplate.class)
public abstract class StructureTemplateEntityMixin {
    @Inject(method = "createEntityIgnoreException", at = @At("RETURN"))
    private static void tfcspells$convertDisplayEquipment(
            ServerLevelAccessor level,
            CompoundTag tag,
            CallbackInfoReturnable<Optional<Entity>> callback) {
        callback.getReturnValue().ifPresent(DisplayEquipmentPlacement::convert);
    }
}
