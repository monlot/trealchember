package local.trialchamber;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class TargetScreen extends Screen {
    public record Target(String name, Item item, ResourceKey<Enchantment> enchantment) {
        public boolean matches(ItemStack stack) {
            if (!stack.is(item)) return false;
            if (enchantment == null) return true;
            return stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                    .keySet().stream().anyMatch(holder -> holder.is(enchantment));
        }
    }

    private static final Target[] TARGETS = {
            new Target("Навершие", Items.HEAVY_CORE, null),
            new Target("Книга: Порыв ветра", Items.ENCHANTED_BOOK, Enchantments.WIND_BURST),
            new Target("Книга: Пробитие", Items.ENCHANTED_BOOK, Enchantments.BREACH),
            new Target("Книга: Плотность", Items.ENCHANTED_BOOK, Enchantments.DENSITY),
            new Target("Книга: Отдача", Items.ENCHANTED_BOOK, Enchantments.KNOCKBACK),
            new Target("Книга: Откидывание", Items.ENCHANTED_BOOK, Enchantments.PUNCH),
            new Target("Книга: Небесная кара", Items.ENCHANTED_BOOK, Enchantments.SMITE),
            new Target("Книга: Добыча", Items.ENCHANTED_BOOK, Enchantments.LOOTING),
            new Target("Книга: Тройной выстрел", Items.ENCHANTED_BOOK, Enchantments.MULTISHOT),
            new Target("Зач. зол. яблоко", Items.ENCHANTED_GOLDEN_APPLE, null),
            new Target("Золотое яблоко", Items.GOLDEN_APPLE, null),
            new Target("Шаблон «Поток»", Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE, null),
            new Target("Узор «Поток»", Items.FLOW_BANNER_PATTERN, null),
            new Target("Пластинка Creator", Items.MUSIC_DISC_CREATOR, null),
            new Target("Алмазный блок", Items.DIAMOND_BLOCK, null),
            new Target("Изумрудный блок", Items.EMERALD_BLOCK, null),
            new Target("Железный блок", Items.IRON_BLOCK, null),
            new Target("Нагрудник", Items.DIAMOND_CHESTPLATE, null),
            new Target("Алмазный топор", Items.DIAMOND_AXE, null),
            new Target("Арбалет", Items.CROSSBOW, null),
            new Target("Зловещая бутылочка", Items.OMINOUS_BOTTLE, null),
            new Target("Алмазы", Items.DIAMOND, null),
            new Target("Изумруды", Items.EMERALD, null),
            new Target("Заряды ветра", Items.WIND_CHARGE, null),
            new Target("Стрелы медлит.", Items.TIPPED_ARROW, null),
    };

    static Target target = TARGETS[0];

    TargetScreen() {
        super(Component.literal("Что должно выпасть"));
    }

    @Override
    protected void init() {
        int columns = 3;
        int rows = (TARGETS.length + columns - 1) / columns;
        int top = Math.max(4, height / 2 - rows * 11);
        for (int i = 0; i < TARGETS.length; i++) {
            Target option = TARGETS[i];
            String label = option == target ? "> " + option.name() : option.name();
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                target = option;
                onClose();
            }).bounds(width / 2 - 156 + i % columns * 105, top + i / columns * 22, 102, 20).build());
        }
    }
}
