package vazkii.botania.common.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.common.ForgeSpawnEggItem;

import vazkii.botania.common.entity.MythicBotanyEntities;
import vazkii.botania.common.item.equipment.bauble.BaubleItem;
import vazkii.botania.common.item.material.RuneItem;
import vazkii.botania.mythicbotany.alftools.AlfsteelArmor;
import vazkii.botania.mythicbotany.alftools.AlfsteelAxe;
import vazkii.botania.mythicbotany.alftools.AlfsteelHelm;
import vazkii.botania.mythicbotany.alftools.AlfsteelPick;
import vazkii.botania.mythicbotany.alftools.AlfsteelSword;
import vazkii.botania.mythicbotany.alftools.AlfsteelTemplateItem;
import vazkii.botania.mythicbotany.alftools.GreatestAuraRing;
import vazkii.botania.mythicbotany.alftools.GreatestManaRing;
import vazkii.botania.mythicbotany.bauble.ItemAndwariRingCursed;
import vazkii.botania.mythicbotany.bauble.ItemFireRing;
import vazkii.botania.mythicbotany.bauble.ItemIceRing;
import vazkii.botania.mythicbotany.kvasir.ItemKvasirMead;
import vazkii.botania.mythicbotany.mimir.FullGjallarHorn;
import vazkii.botania.mythicbotany.misc.ItemFadedNetherStar;

import static vazkii.botania.common.registry.BotaniaRegistrars.MYTHICBOTANY;

public class MythicBotanyItems {
	public static final Item asgardRune = MYTHICBOTANY.item("asgard_rune", new RuneItem(new Properties()));
	public static final Item vanaheimRune = MYTHICBOTANY.item("vanaheim_rune", new RuneItem(new Properties()));
	public static final Item alfheimRune = MYTHICBOTANY.item("alfheim_rune", new RuneItem(new Properties()));
	public static final Item midgardRune = MYTHICBOTANY.item("midgard_rune", new RuneItem(new Properties()));
	public static final Item joetunheimRune = MYTHICBOTANY.item("joetunheim_rune", new RuneItem(new Properties()));
	public static final Item muspelheimRune = MYTHICBOTANY.item("muspelheim_rune", new RuneItem(new Properties()));
	public static final Item niflheimRune = MYTHICBOTANY.item("niflheim_rune", new RuneItem(new Properties()));
	public static final Item nidavellirRune = MYTHICBOTANY.item("nidavellir_rune", new RuneItem(new Properties()));
	public static final Item helheimRune = MYTHICBOTANY.item("helheim_rune", new RuneItem(new Properties()));
	public static final Item alfsteelIngot = MYTHICBOTANY.item("alfsteel_ingot", new Item(new Properties()));
	public static final Item alfsteelNugget = MYTHICBOTANY.item("alfsteel_nugget", new Item(new Properties()));
	public static final Item alfsteelTemplate = MYTHICBOTANY.item("alfsteel_template", new AlfsteelTemplateItem());
	public static final Item alfsteelSword = MYTHICBOTANY.item("alfsteel_sword", new AlfsteelSword(new Properties().stacksTo(1).fireResistant()));
	public static final Item alfsteelPick = MYTHICBOTANY.item("alfsteel_pick", new AlfsteelPick(new Properties().stacksTo(1).fireResistant()));
	public static final Item alfsteelAxe = MYTHICBOTANY.item("alfsteel_axe", new AlfsteelAxe(new Properties().stacksTo(1).fireResistant()));
	public static final Item alfsteelHelmet = MYTHICBOTANY.item("alfsteel_helmet", new AlfsteelHelm(new Properties().stacksTo(1).fireResistant()));
	public static final Item alfsteelChestplate = MYTHICBOTANY.item("alfsteel_chestplate", new AlfsteelArmor(ArmorItem.Type.CHESTPLATE, new Properties().stacksTo(1).fireResistant()));
	public static final Item alfsteelLeggings = MYTHICBOTANY.item("alfsteel_leggings", new AlfsteelArmor(ArmorItem.Type.LEGGINGS, new Properties().stacksTo(1).fireResistant()));
	public static final Item alfsteelBoots = MYTHICBOTANY.item("alfsteel_boots", new AlfsteelArmor(ArmorItem.Type.BOOTS, new Properties().stacksTo(1).fireResistant()));
	public static final Item manaRingGreatest = MYTHICBOTANY.item("mana_ring_greatest", new GreatestManaRing(new Properties().stacksTo(1).fireResistant()));
	public static final Item auraRingGreatest = MYTHICBOTANY.item("aura_ring_greatest", new GreatestAuraRing(new Properties().stacksTo(1).fireResistant()));
	public static final Item fadedNetherStar = MYTHICBOTANY.itemHidden("faded_nether_star", new ItemFadedNetherStar());
	public static final Item fireRing = MYTHICBOTANY.item("fire_ring", new ItemFireRing(new Properties().stacksTo(1)));
	public static final Item iceRing = MYTHICBOTANY.item("ice_ring", new ItemIceRing(new Properties().stacksTo(1)));
	public static final Item gjallarHornEmpty = MYTHICBOTANY.item("gjallar_horn_empty", new Item(new Properties().stacksTo(1)));
	public static final Item gjallarHornFull = MYTHICBOTANY.item("gjallar_horn_full", new FullGjallarHorn(new Properties().stacksTo(1)));
	public static final Item cursedAndwariRing = MYTHICBOTANY.item("cursed_andwari_ring", new ItemAndwariRingCursed(new Properties().stacksTo(1)));
	public static final Item andwariRing = MYTHICBOTANY.item("andwari_ring", new BaubleItem(new Properties().stacksTo(1).durability(32)) {});
	public static final Item fimbultyrTablet = MYTHICBOTANY.item("fimbultyr_tablet", new Item(new Properties()));
	public static final Item kvasirBlood = MYTHICBOTANY.item("kvasir_blood", new Item(new Properties().stacksTo(8)));
	public static final Item kvasirMead = MYTHICBOTANY.item("kvasir_mead", new ItemKvasirMead(new Properties().stacksTo(8)));
	public static final Item dreamCherry = MYTHICBOTANY.item("dream_cherry", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(10).saturationMod(1.2f).effect(() -> new MobEffectInstance(MobEffects.GLOWING, 20 * 5, 0), 0.3f).build())));
	public static final Item rawElementium = MYTHICBOTANY.item("raw_elementium", new Item(new Item.Properties()));
	public static final Item alfPixieSpawnEgg = MYTHICBOTANY.item("alf_pixie_spawn_egg", new ForgeSpawnEggItem(() -> MythicBotanyEntities.alfPixie, 0xFFB9E2, 0xC6C6A1, new Item.Properties()));

	public static void init() {}
}
