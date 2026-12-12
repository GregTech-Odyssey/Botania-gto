package vazkii.botania.api.mana;

/**
 * An item that has this capability can contain mana.
 */
public interface ManaItem extends ManaEndpoint {

    long getMana();

    long getMaxMana();

    boolean isNoExport();
}
