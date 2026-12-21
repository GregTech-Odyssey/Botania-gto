package vazkii.botania.mythicbotany.alfheim.content;

import vazkii.botania.mythicbotany.MythicBotany;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import vazkii.botania.client.model.BotaniaModelLayers;

import javax.annotation.Nonnull;

public class AlfPixieRender extends MobRenderer<AlfPixie, AlfPixieModel> {
    
    private static final ResourceLocation TEXTURE = MythicBotany.resource("textures/entity/alf_pixie.png");

    public AlfPixieRender(EntityRendererProvider.Context context) {
        super(context, new AlfPixieModel(context.bakeLayer(BotaniaModelLayers.PIXIE)), 0);
    }
    
    @Nonnull
    @Override
    public ResourceLocation getTextureLocation(@Nonnull AlfPixie entity) {
        return TEXTURE;
    }
}
