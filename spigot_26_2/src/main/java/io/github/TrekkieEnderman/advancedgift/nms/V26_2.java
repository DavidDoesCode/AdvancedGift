/*
 * Copyright (c) 2026 TrekkieEnderman
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.github.TrekkieEnderman.advancedgift.nms;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.hover.content.Content;
import net.minecraft.core.component.DataComponentPatch;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Supports 26.2, 26.3, 26.4 and 26.4.1. The server internals used here are the same in all of them, which the
 * compatibility job in .github/workflows/release.yml checks on every release.
 */
public class V26_2 implements NMSInterface {
    private final DynamicOps<JsonElement> dynamicOps = CraftRegistry.getMinecraftRegistry()
            .createSerializationContext(JsonOps.INSTANCE);

    public V26_2() {
        // Fail here instead of on the first gift if a newer server changed these internals,
        // so the plugin can fall back to reflection.
        final ItemStack item = new ItemStack(Material.DIRT);
        getAsJsonString(item);
        getAsHoverEvent(item);
    }

    @Override
    @NotNull public String getAsJsonString(ItemStack item) {
        net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(item);
        return net.minecraft.world.item.ItemStack.CODEC.encodeStart(dynamicOps, nmsItemStack)
                .result().orElseGet(JsonObject::new).toString();
    }

    @Override
    @NotNull public Optional<HoverEvent> getAsHoverEvent(ItemStack item) {
        return Optional.of(new HoverEvent(HoverEvent.Action.SHOW_ITEM,
                new Item(getKey(item), item.getAmount(), getComponents(item))));
    }

    private JsonObject getComponents(ItemStack itemStack) {
        net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(itemStack);
        return (JsonObject) DataComponentPatch.CODEC.encodeStart(dynamicOps, nmsItemStack.getComponentsPatch())
                .result().orElseGet(JsonObject::new);
    }

    @SuppressWarnings("deprecation") // Spigot #getKeyOrNull() does not exist in Paper API.
    private @Nullable String getKey(ItemStack item) {
        final Material material = item.getType();
        try {
            return material.getKey().toString();
        } catch (IllegalStateException ignored) {
            return null;
        }
    }

    /**
     * Mimics {@link net.md_5.bungee.api.chat.hover.content.Item} but with data components instead of item tags.
     */
    static class Item extends Content {
        private final String id;
        private final int count;
        private final Object components;

        Item(String id, int count, Object components) {
            this.id = id;
            this.count = count;
            this.components = components;
        }

        public String getId() {
            return id;
        }

        public int getCount() {
            return count;
        }

        public Object getComponents() {
            return components;
        }

        @Override
        public HoverEvent.Action requiredAction() {
            return HoverEvent.Action.SHOW_ITEM;
        }
    }
}
