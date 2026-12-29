package local.trialchamber;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class TrialChamber implements ClientModInitializer {
    private record Preview(Object server, ResourceKey<Level> dimension, UUID player,
                           BlockPos pos, long time, ItemStack item) {}

    private static final AtomicReference<Preview> PREVIEW = new AtomicReference<>();
    private static WeakReference<VaultBlockEntity> clicked = new WeakReference<>(null);
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bvxtrialchamber.toggle", InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC));

        KeyMapping menu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "Меню выбора награды", InputConstants.KEY_J, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) {
                client.gui.setScreen(new TargetScreen());
            }
            while (toggle.consumeClick()) {
                enabled = !enabled;
                client.gui.hud.setOverlayMessage(Component.literal(
                        "Автоклик навершия: " + (enabled ? "вкл" : "выкл")), false);
            }
            tick(client);
        });

        // Запоминаем показанный предмет (используется только в одиночной игре)
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            Minecraft client = Minecraft.getInstance();
            if (!enabled || !level.isClientSide() || player != client.player
                    || !player.getItemInHand(hand).is(Items.OMINOUS_TRIAL_KEY)) {
                return InteractionResult.PASS;
            }
            var server = client.getSingleplayerServer();
            BlockPos pos = hit.getBlockPos();
            if (server != null && !server.isPublished() && active(level.getBlockState(pos))
                    && level.getBlockEntity(pos) instanceof VaultBlockEntity vault) {
                PREVIEW.set(new Preview(server, level.dimension(), player.getUUID(), pos.immutable(),
                        System.nanoTime(), vault.getSharedData().getDisplayItem().copy()));
            }
            return InteractionResult.PASS;
        });
    }

    public static boolean active(BlockState state) {
        return state.is(Blocks.VAULT) && state.getValue(VaultBlock.OMINOUS)
                && state.getValue(VaultBlock.STATE) == VaultState.ACTIVE;
    }

    public static ItemStack takePreview(ServerLevel level, BlockPos pos, Player player) {
        Preview p = PREVIEW.getAndSet(null);
        if (p == null || p.server() != level.getServer() || !p.dimension().equals(level.dimension())
                || !p.player().equals(player.getUUID()) || !p.pos().equals(pos)
                || System.nanoTime() - p.time() > 2_000_000_000L) {
            return ItemStack.EMPTY;
        }
        return p.item();
    }

    private static boolean blockedServer(Minecraft client) {
        ServerData server = client.getCurrentServer();
        if (server == null) return false;
        String host = server.ip.toLowerCase(Locale.ROOT).split(":")[0];
        for (String blocked : new String[] {"bvx.su", "mc.wtime.su"}) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) return true;
        }
        return false;
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        VaultBlockEntity last = clicked.get();
        if (last != null && (last.isRemoved() || last.getLevel() != client.level
                || !TargetScreen.target.matches(last.getSharedData().getDisplayItem()))) {
            clicked.clear();
        }
        if (!enabled || player == null || client.level == null || client.gameMode == null
                || client.gui.screen() != null || !client.isWindowActive() || !player.isAlive()
                || player.isSpectator() || player.isUsingItem() || player.isShiftKeyDown()
                || client.gameMode.isDestroying() || blockedServer(client)
                || !(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() == HitResult.Type.MISS) {
            return;
        }
        InteractionHand hand = player.getMainHandItem().is(Items.OMINOUS_TRIAL_KEY)
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack key = player.getItemInHand(hand);
        if (!key.is(Items.OMINOUS_TRIAL_KEY) || player.getCooldowns().isOnCooldown(key)) return;

        BlockPos pos = hit.getBlockPos();
        if (!active(client.level.getBlockState(pos)) || !player.isWithinBlockInteractionRange(pos, 0.0)
                || !(client.level.getBlockEntity(pos) instanceof VaultBlockEntity vault)
                || vault == clicked.get()
                || !TargetScreen.target.matches(vault.getSharedData().getDisplayItem())) {
            return;
        }
        clicked = new WeakReference<>(vault);
        if (client.gameMode.useItemOn(player, hand, hit).consumesAction()) {
            player.swing(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        }
    }
}
