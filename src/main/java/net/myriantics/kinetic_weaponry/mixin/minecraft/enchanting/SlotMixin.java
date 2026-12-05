package net.myriantics.kinetic_weaponry.mixin.minecraft.enchanting;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.myriantics.kinetic_weaponry.tag.KWItemTags;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slot.class)
public abstract class SlotMixin {
    @WrapOperation(
            method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getMaxStackSize()I")
    )
    private int kinetic_weaponry$replaceStackSizeOnGrindstoneInputSlots(ItemStack instance, Operation<Integer> original) {
        if (this.kinetic_weaponry$checkSingleStackabilityTagOnGrindstoneInputSlots(instance)) {
            return 1;
        }
        return original.call(instance);
    }

    @Unique
    protected boolean kinetic_weaponry$checkSingleStackabilityTagOnGrindstoneInputSlots(ItemStack stack) {
        return false;
    }


    @Mixin(targets = {"net.minecraft.world.inventory.GrindstoneMenu$2", "net.minecraft.world.inventory.GrindstoneMenu$3"})
    public static abstract class GrindstoneInputSlotMixin extends SlotMixin {
        @Override
        protected boolean kinetic_weaponry$checkSingleStackabilityTagOnGrindstoneInputSlots(ItemStack stack) {
            return stack.is(KWItemTags.CAPS_STACK_SIZE_AT_ONE_IN_GRINDSTONE);
        }
    }
}
