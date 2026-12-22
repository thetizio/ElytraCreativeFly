package com.tizio.elytracreativefly;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class ElytraCreativeFly implements ModInitializer {

    public static final boolean TRINKET_LOADED = FabricLoader.getInstance().isModLoaded("trinkets");

    public static final TagKey<Item> ELYTRAS = TagKey.of(RegistryKeys.ITEM, Identifier.of("elytracreativefly", "elytra"));

	@Override
	public void onInitialize() {

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            checkElytraAndFly(newPlayer);
        });

        ServerEntityEvents.EQUIPMENT_CHANGE.register((livingEntity, equipmentSlot, itemStackOld, itemStackNew) -> {
            if (livingEntity instanceof PlayerEntity player && equipmentSlot == EquipmentSlot.CHEST) {
                if (!ElytraCreativeFly.TRINKET_LOADED || !TrinketsCompat.hasElytra(player)) {
                    if (itemStackNew.isIn(ELYTRAS)) {
                        player.getAbilities().allowFlying = true;
                        player.sendAbilitiesUpdate();
                    } else {
                        if (!player.isCreative() && !player.isSpectator()) {
                            player.getAbilities().allowFlying = false;
                            player.getAbilities().flying = false;
                            player.sendAbilitiesUpdate();
                        }
                    }
                }
            }
        });

        if (TRINKET_LOADED) TrinketsCompat.init();
	}

    public static void checkElytraAndFly(ServerPlayerEntity player) {
        ItemStack item = player.getEquippedStack(EquipmentSlot.CHEST);
        if (item.isIn(ELYTRAS) || (TRINKET_LOADED && TrinketsCompat.hasElytra(player))) {
            player.getAbilities().allowFlying = true;
            player.sendAbilitiesUpdate();
        }
    }

}