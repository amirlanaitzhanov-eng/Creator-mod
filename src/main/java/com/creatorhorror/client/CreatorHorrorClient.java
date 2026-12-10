package com.creatorhorror.client;

import com.creatorhorror.CreatorHorror;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class CreatorHorrorClient implements ClientModInitializer {
    public static final EntityModelLayer CREATOR_LAYER = new EntityModelLayer(Identifier.of(CreatorHorror.MOD_ID, "creator"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(CREATOR_LAYER, CreatorModel::getTexturedModelData);
        EntityRendererRegistry.register(CreatorHorror.CREATOR, CreatorRenderer::new);
    }
}
