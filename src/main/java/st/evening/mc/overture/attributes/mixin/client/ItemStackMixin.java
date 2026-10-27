package st.evening.mc.overture.attributes.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import st.evening.mc.overture.attributes.util.AttributeHelper;
import st.evening.mc.prelude.api.util.game.ClientSide;

import java.util.Map;

@ClientSide.Physical
@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @WrapOperation(
            method = "getTooltip(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/util/ITooltipFlag;)" +
                    "Ljava/util/List;",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/entity/ai/attributes/AttributeModifier;getAmount()D"
                    ),
                    to = @At(
                            value = "CONSTANT",
                            args = "stringValue=Unbreakable"
                    )
            ),
            at = @At(
                    value = "FIELD",
                    opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/util/text/TextFormatting;BLUE:Lnet/minecraft/util/text/TextFormatting;",
                    ordinal = 0
            ),
            order = 500 // hard to extract the pos/neg colours so we just go early to let other mods modify it later
    )
    public TextFormatting getTooltip_BLUE(final Operation<TextFormatting> original,
                                          @Nullable final EntityPlayer playerIn,
                                          // this is a bit brittle...
                                          @Local(name = "entry") final Map.Entry<String, AttributeModifier> entry) {
        return AttributeHelper.INSTANCE.getDispositionColour(
                playerIn, entry.getKey(), TextFormatting.BLUE, TextFormatting.RED);
    }

    @WrapOperation(
            method = "getTooltip(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/util/ITooltipFlag;)" +
                    "Ljava/util/List;",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/entity/ai/attributes/AttributeModifier;getAmount()D"
                    ),
                    to = @At(
                            value = "CONSTANT",
                            args = "stringValue=Unbreakable"
                    )
            ),
            at = @At(
                    value = "FIELD",
                    opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/util/text/TextFormatting;RED:Lnet/minecraft/util/text/TextFormatting;",
                    ordinal = 0
            ),
            order = 500 // ditto^
    )
    public TextFormatting getTooltip_RED(final Operation<TextFormatting> original,
                                         @Nullable final EntityPlayer playerIn,
                                         // ditto^
                                         @Local(name = "entry") final Map.Entry<String, AttributeModifier> entry) {
        return AttributeHelper.INSTANCE.getDispositionColour(
                playerIn, entry.getKey(), TextFormatting.RED, TextFormatting.BLUE);
    }
}
