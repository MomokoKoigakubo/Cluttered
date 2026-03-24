package net.redchujelly.cluttered.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.redchujelly.cluttered.entity.ChairEntity;

public class ChairEntityRenderer extends EntityRenderer<ChairEntity, EntityRenderState> {

    public ChairEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }
}