package com.creatorhorror;

import com.creatorhorror.command.CreatorCommands;
import com.creatorhorror.entity.CreatorEntity;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.sound.SoundEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreatorHorror implements ModInitializer {
    public static final String MOD_ID = "creatorhorror";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final SoundEvent HORROR_MUSIC = Registry.register(
            Registries.SOUND_EVENT,
            Identifier.of(MOD_ID, "horror_ambience"),
            SoundEvent.of(Identifier.of(MOD_ID, "horror_ambience"))
    );

    public static final EntityType<CreatorEntity> CREATOR = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "creator"),
            EntityType.Builder.create(CreatorEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.25f, 2.35f)
                    .maxTrackingRange(64)
                    .trackingTickInterval(2)
                    .build()
    );

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(CREATOR, CreatorEntity.createAttributes());
        CreatorCommands.register();
        LOGGER.info("Creator Horror loaded for Minecraft 1.21.1");
    }
}
