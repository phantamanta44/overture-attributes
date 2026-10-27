package st.evening.mc.overture.attributes.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.Tuple;
import net.minecraft.util.text.TextFormatting;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import st.evening.mc.overture.attributes.util.AttributeHelper;
import st.evening.mc.prelude.api.util.game.ClientSide;

@ClientSide.Physical
@Mixin(PotionUtils.class)
abstract class PotionUtilsMixin {
    @WrapOperation(
            method = "addPotionTooltip(Lnet/minecraft/item/ItemStack;Ljava/util/List;F)V",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/entity/ai/attributes/AttributeModifier;getAmount()D"
                    )
            ),
            at = @At(
                    value = "FIELD",
                    opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/util/text/TextFormatting;BLUE:Lnet/minecraft/util/text/TextFormatting;"
            ),
            order = 500 // hard to extract the pos/neg colours so we just go early to let other mods modify it later
    )
    private static TextFormatting addPotionTooltip_BLUE(final Operation<TextFormatting> original,
                                                        @Local(name = "tuple") final Tuple<String, AttributeModifier> tuple) {
        return AttributeHelper.INSTANCE.getDispositionColour(
                null, tuple.getFirst(), TextFormatting.BLUE, TextFormatting.RED);
    }

    @WrapOperation(
            method = "addPotionTooltip(Lnet/minecraft/item/ItemStack;Ljava/util/List;F)V",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/entity/ai/attributes/AttributeModifier;getAmount()D"
                    )
            ),
            at = @At(
                    value = "FIELD",
                    opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/util/text/TextFormatting;RED:Lnet/minecraft/util/text/TextFormatting;"
            ),
            order = 500 // ditto^
    )
    private static TextFormatting addPotionTooltip_RED(final Operation<TextFormatting> original,
                                                       @Local(name = "tuple") final Tuple<String, AttributeModifier> tuple) {
        return AttributeHelper.INSTANCE.getDispositionColour(
                null, tuple.getFirst(), TextFormatting.RED, TextFormatting.BLUE);
    }
}
