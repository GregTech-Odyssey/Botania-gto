package vazkii.botania.api;

import net.minecraft.world.entity.Entity;

public interface BotaniaAPI {

    String MODID = "botania";
    BotaniaAPI INSTANCE = new BotaniaAPI() {};

    static BotaniaAPI instance() {
        return INSTANCE;
    }

    default boolean hasSolegnoliaAround(Entity e) {
        return false;
    }
}
