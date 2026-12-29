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
import net.minecraft.world.item.Items;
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
            target = "Lnet/minecraft/world/level/block/entity/vault/VaultBlockEntity$Server;resolveItemsToEject(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/entity/vault/VaultConfig;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"))
    private static List<ItemStack> trialchamber$previewFirst(List<ItemStack> loot,
            ServerLevel level, BlockPos pos, BlockState state, VaultConfig config,
            VaultServerData data, VaultSharedData shared, Player player, ItemStack key) {
        if (loot.isEmpty() || !TrialChamber.active(state) || !key.is(Items.OMINOUS_TRIAL_KEY)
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
        result.add(preview); // хранилище выдаёт последний элемент первым
        return result;
    }
}
