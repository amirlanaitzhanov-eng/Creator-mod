package com.creatorhorror.client;

import com.creatorhorror.CreatorHorror;
import com.creatorhorror.entity.CreatorEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class CreatorRenderer extends MobEntityRenderer<CreatorEntity, CreatorModel> {
    private static final Identifier TEXTURE = Identifier.of(CreatorHorror.MOD_ID, "textures/entity/creator.png");

    public CreatorRenderer(EntityRendererFactory.Context context) {
        super(context, new CreatorModel(context.getPart(CreatorHorrorClient.CREATOR_LAYER)), 0.85f);
    }

    @Override
    public Identifier getTexture(CreatorEntity entity) { return TEXTURE; }
}
