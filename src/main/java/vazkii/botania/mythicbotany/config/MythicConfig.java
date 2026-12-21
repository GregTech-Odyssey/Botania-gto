package vazkii.botania.mythicbotany.config;

import net.minecraftforge.common.ForgeConfigSpec;
import vazkii.botania.common.block.flower.generating.WitherAconite;
import vazkii.botania.mythicbotany.mjoellnir.MjoellnirHoldRequirement;

public class MythicConfig {

    public static final ForgeConfigSpec COMMON_CONFIG;

    private static final ForgeConfigSpec.BooleanValue CFG_ENABLE_ALFHEIM;
    private static final ForgeConfigSpec.BooleanValue CFG_LOCK_ALFHEIM;
    private static final ForgeConfigSpec.BooleanValue CFG_REPLACE_GAIA_RECIPE;
    private static final ForgeConfigSpec.BooleanValue CFG_ADD_EXTRA_RING_SLOT;
    private static final ForgeConfigSpec.IntValue CFG_WITHER_ACONITE_MANA;
    private static final ForgeConfigSpec.DoubleValue CFG_RAIN_BASE;
    private static final ForgeConfigSpec.DoubleValue CFG_RAIN_RAIN;
    private static final ForgeConfigSpec.DoubleValue CFG_RAIN_THUNDER;
    private static final ForgeConfigSpec.DoubleValue CFG_RAIN_DRY_GRASS;
    private static final ForgeConfigSpec.DoubleValue CFG_RAIN_VIVID_GRASS;
    private static final ForgeConfigSpec.DoubleValue CFG_RAIN_ENCHANTED_SOIL;
    private static final ForgeConfigSpec.DoubleValue CFG_REACH_MODIFIER;
    private static final ForgeConfigSpec.DoubleValue CFG_KNOCKBACK_MODIFIER;
    private static final ForgeConfigSpec.DoubleValue CFG_SPEED_MODIFIER;
    private static final ForgeConfigSpec.DoubleValue CFG_JUMP_MODIFIER;
    private static final ForgeConfigSpec.DoubleValue CFG_SWORD_DAMAGE;
    private static final ForgeConfigSpec.DoubleValue CFG_SWORD_SPEED;
    private static final ForgeConfigSpec.EnumValue<MjoellnirHoldRequirement> CFG_MJOELLNIR_REQ;
    private static final ForgeConfigSpec.EnumValue<MjoellnirHoldRequirement> CFG_MJOELLNIR_REQ_THOR;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_MELEE;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_RANGED;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_ENCH_MULT;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_SEC_MULT;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_SEC_LIGHTNING;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_ATK_SPEED;
    private static final ForgeConfigSpec.DoubleValue CFG_MJOELLNIR_SPEED_MULT;
    private static final ForgeConfigSpec.IntValue CFG_MJOELLNIR_COOLDOWN;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        CFG_ENABLE_ALFHEIM = b.define("enableAlfheim", true);
        CFG_LOCK_ALFHEIM = b.define("lockAlfheim", true);
        CFG_REPLACE_GAIA_RECIPE = b.define("replaceGaiaRecipe", true);
        CFG_ADD_EXTRA_RING_SLOT = b.define("addExtraRingSlot", true);

        b.push("flowers");
        CFG_WITHER_ACONITE_MANA = b.defineInRange("witherAconiteMana", WitherAconite.DEFAULT_MANA_PER_STAR, 1, Integer.MAX_VALUE);
        b.push("raindeletia");
        CFG_RAIN_BASE = b.defineInRange("base", 5.0, 0.0, Double.MAX_VALUE);
        CFG_RAIN_RAIN = b.defineInRange("rain", 0.09, 0.0, Double.MAX_VALUE);
        CFG_RAIN_THUNDER = b.defineInRange("thunder", 3.0, 0.0, Double.MAX_VALUE);
        CFG_RAIN_DRY_GRASS = b.defineInRange("dry_grass", 0.5, 0.0, Double.MAX_VALUE);
        CFG_RAIN_VIVID_GRASS = b.defineInRange("vivid_grass", 2.0, 0.0, Double.MAX_VALUE);
        CFG_RAIN_ENCHANTED_SOIL = b.defineInRange("enchanted_soil", 5.0, 0.0, Double.MAX_VALUE);
        b.pop();
        b.pop();

        b.push("alftools");
        CFG_REACH_MODIFIER = b.defineInRange("reach_modifier", 2.0, 0.0, Double.MAX_VALUE);
        CFG_KNOCKBACK_MODIFIER = b.defineInRange("knockback_resistance_modifier", 1.0, 0.0, Double.MAX_VALUE);
        CFG_SPEED_MODIFIER = b.defineInRange("speed_modifier", 0.05, 0.0, Double.MAX_VALUE);
        CFG_JUMP_MODIFIER = b.defineInRange("jump_modifier", 0.025, 0.0, Double.MAX_VALUE);
        b.push("tool_values");
        CFG_SWORD_DAMAGE = b.defineInRange("sword_damage", 12.0, -Double.MAX_VALUE, Double.MAX_VALUE);
        CFG_SWORD_SPEED = b.defineInRange("sword_speed", 2.4, -Double.MAX_VALUE, Double.MAX_VALUE);
        b.pop();
        b.pop();

        b.push("mjoellnir");
        CFG_MJOELLNIR_REQ = b.defineEnum("requirement", MjoellnirHoldRequirement.EFFECT);
        CFG_MJOELLNIR_REQ_THOR = b.defineEnum("requirement_thor", MjoellnirHoldRequirement.NOTHING);
        CFG_MJOELLNIR_MELEE = b.defineInRange("base_damage_melee", 25.0, 1.0, Double.MAX_VALUE);
        CFG_MJOELLNIR_RANGED = b.defineInRange("base_damage_ranged", 25.0, 1.0, Double.MAX_VALUE);
        CFG_MJOELLNIR_ENCH_MULT = b.defineInRange("enchantment_multiplier", 5.0, 1.0, Double.MAX_VALUE);
        CFG_MJOELLNIR_SEC_MULT = b.defineInRange("secondary_target_multiplier", 0.4, 0.0, 1.0);
        CFG_MJOELLNIR_SEC_LIGHTNING = b.defineInRange("secondary_lightning_chance", 0.25, 0.0, 1.0);
        CFG_MJOELLNIR_ATK_SPEED = b.defineInRange("base_attack_speed", -3.5, -Double.MAX_VALUE, Double.MAX_VALUE);
        CFG_MJOELLNIR_SPEED_MULT = b.defineInRange("attack_speed_multiplier", 0.2, 0.0, Double.MAX_VALUE);
        CFG_MJOELLNIR_COOLDOWN = b.defineInRange("ranged_cooldown", 120, 0, Integer.MAX_VALUE);
        b.pop();

        COMMON_CONFIG = b.build();
    }

    public static void syncFromSpec() {
        enableAlfheim = CFG_ENABLE_ALFHEIM.get();
        lockAlfheim = CFG_LOCK_ALFHEIM.get();
        replaceGaiaRecipe = CFG_REPLACE_GAIA_RECIPE.get();
        addExtraRingSlot = CFG_ADD_EXTRA_RING_SLOT.get();
        flowers.witherAconiteMana = CFG_WITHER_ACONITE_MANA.get();
        flowers.raindeletia.base = CFG_RAIN_BASE.get().floatValue();
        flowers.raindeletia.rain = CFG_RAIN_RAIN.get().floatValue();
        flowers.raindeletia.thunder = CFG_RAIN_THUNDER.get().floatValue();
        flowers.raindeletia.dry_grass = CFG_RAIN_DRY_GRASS.get().floatValue();
        flowers.raindeletia.vivid_grass = CFG_RAIN_VIVID_GRASS.get().floatValue();
        flowers.raindeletia.enchanted_soil = CFG_RAIN_ENCHANTED_SOIL.get().floatValue();
        alftools.reach_modifier = CFG_REACH_MODIFIER.get();
        alftools.knockback_resistance_modifier = CFG_KNOCKBACK_MODIFIER.get();
        alftools.speed_modifier = CFG_SPEED_MODIFIER.get();
        alftools.jump_modifier = CFG_JUMP_MODIFIER.get().floatValue();
        alftools.tool_values.sword_damage = CFG_SWORD_DAMAGE.get();
        alftools.tool_values.sword_speed = CFG_SWORD_SPEED.get();
        mjoellnir.requirement = CFG_MJOELLNIR_REQ.get();
        mjoellnir.requirement_thor = CFG_MJOELLNIR_REQ_THOR.get();
        mjoellnir.base_damage_melee = CFG_MJOELLNIR_MELEE.get().floatValue();
        mjoellnir.base_damage_ranged = CFG_MJOELLNIR_RANGED.get().floatValue();
        mjoellnir.enchantment_multiplier = CFG_MJOELLNIR_ENCH_MULT.get().floatValue();
        mjoellnir.secondary_target_multiplier = CFG_MJOELLNIR_SEC_MULT.get().floatValue();
        mjoellnir.secondary_lightning_chance = CFG_MJOELLNIR_SEC_LIGHTNING.get().floatValue();
        mjoellnir.base_attack_speed = CFG_MJOELLNIR_ATK_SPEED.get().floatValue();
        mjoellnir.attack_speed_multiplier = CFG_MJOELLNIR_SPEED_MULT.get().floatValue();
        mjoellnir.ranged_cooldown = CFG_MJOELLNIR_COOLDOWN.get();
    }

    public static boolean enableAlfheim = true;
    public static boolean lockAlfheim = true;
    public static boolean replaceGaiaRecipe = true;
    public static boolean addExtraRingSlot = true;

    public static class flowers {
        public static int witherAconiteMana = WitherAconite.DEFAULT_MANA_PER_STAR;

        public static class raindeletia {
            public static float base = 5;
            public static float rain = 0.09f;
            public static float thunder = 3;
            public static float dry_grass = 0.5f;
            public static float vivid_grass = 2;
            public static float enchanted_soil = 5;
        }
    }

    public static class alftools {
        public static double reach_modifier = 2;
        public static double knockback_resistance_modifier = 1;
        public static double speed_modifier = 0.05;
        public static float jump_modifier = 0.025f;

        public static class durability {
            public static ToolDamageStats sword = new ToolDamageStats(4600, 200);
            public static ToolDamageStats axe = new ToolDamageStats(4600, 200);
            public static ToolDamageStats pickaxe = new ToolDamageStats(4600, 200);
            public static ToolDamageStats armor = new ToolDamageStats(5200, 100);
        }

        public static class tool_values {
            public static double sword_damage = 12;
            public static double sword_speed = 2.4;
        }

        public static class armor_values {
            public static ArmorStats helmet = new ArmorStats(3, 3);
            public static ArmorStats chestplate = new ArmorStats(8, 3);
            public static ArmorStats leggings = new ArmorStats(6, 3);
            public static ArmorStats boots = new ArmorStats(3, 3);
        }
    }

    public static class mjoellnir {
        public static MjoellnirHoldRequirement requirement = MjoellnirHoldRequirement.EFFECT;
        public static MjoellnirHoldRequirement requirement_thor = MjoellnirHoldRequirement.NOTHING;
        public static float base_damage_melee = 25;
        public static float base_damage_ranged = 25;
        public static float enchantment_multiplier = 5;
        public static float secondary_target_multiplier = 0.4f;
        public static float secondary_lightning_chance = 0.25f;
        public static float base_attack_speed = -3.5f;
        public static float attack_speed_multiplier = 0.2f;
        public static int ranged_cooldown = 120;
    }
}
