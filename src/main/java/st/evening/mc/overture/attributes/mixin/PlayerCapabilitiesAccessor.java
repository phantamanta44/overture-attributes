package st.evening.mc.overture.attributes.mixin;

import net.minecraft.entity.player.PlayerCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerCapabilities.class)
public interface PlayerCapabilitiesAccessor {
    @Accessor("flySpeed")
    void overtureattributes$flySpeed(float value);
}
