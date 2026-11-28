package com.poderes.elementais;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;

public class ElementosMod implements ModInitializer {
    public static final String MOD_ID = "poderes_elementais";
    public static final Map<Element, Item> STAFFS = new EnumMap<>(Element.class);

    @Override
    public void onInitialize() {
        ModParticles.register();
        Sched.init();
        for (Element e : Element.values()) {
            Item staff = new ElementStaff(e, new Item.Properties().stacksTo(1));
            Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath(MOD_ID, "staff_" + e.id), staff);
            STAFFS.put(e, staff);
        }
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> STAFFS.values().forEach(entries::accept));
    }
}
