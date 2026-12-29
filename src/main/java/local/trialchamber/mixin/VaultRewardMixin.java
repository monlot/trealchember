package local.trialchamber.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import java.util.List;
import local.trialchamber.TrialChamber;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import net.minecraft.world.level.block.entity.vault.VaultSharedData;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VaultBlockEntity.Server.class)
abstract class VaultRewardMixin {
    @ModifyExpressionValue(method = "tryInsertKey", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/vault/VaultBlockEntity$Server;resolveItemsToEject"))
    private static List<ItemStack> trialchamber$previewFirst(List<ItemStack> loot,
            ServerLevel level, BlockPos pos, BlockState state, VaultConfig config,
            VaultServerData data, VaultSharedData shared, Player player) {
        if (loot.isEmpty() || !TrialChamber.active(state)
                || !(level.getServer() instanceof IntegratedServer server) || server.isPublished()) {
            return loot;
        }
        ItemStack preview = TrialChamber.takePreview(level, pos, player);
        if (preview.isEmpty()) return loot;
        List<ItemStack> result = new ArrayList<>(loot);
        for (int i = 0; i < result.size(); i++) {
            if (ItemStack.isSameItemSameComponents(result.get(i), preview)) {
                result.remove(i);
                break;
            }
        }
        result.add(preview);
        return result;
    }
}
