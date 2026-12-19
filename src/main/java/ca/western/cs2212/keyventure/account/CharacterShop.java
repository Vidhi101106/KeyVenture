package ca.western.cs2212.keyventure.account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Manages cosmetic character catalog pricing, purchasing with player points,
 * and equipping unlocked characters.
 *
 * AI Assistance Tool Used: Gemini
 * @author Vaishnarvee
 */
public class CharacterShop {

    /** Default starter character identifier included with every profile. */
    public static final String DEFAULT_CHARACTER = "default";

    // Ordered map of character IDs to their point costs
    private final Map<String, Integer> characterCatalog;

    /**
     * Creates a character shop populated with the default character catalog.
     */
    public CharacterShop() {
        this.characterCatalog = new LinkedHashMap<>();
        this.characterCatalog.put(DEFAULT_CHARACTER, 0);
        this.characterCatalog.put("knight", 100);
        this.characterCatalog.put("mage", 250);
        this.characterCatalog.put("ranger", 400);
        this.characterCatalog.put("dragon", 600);
    }

    // AI assistance: helped structure catalog validation, default entry setup, and the trimmed ID insertion.
    /**
     * Creates a character shop with a custom catalog of character prices.
     *
     * @param customCatalog map of character IDs to non-negative point costs
     * @throws IllegalArgumentException if {@code customCatalog} is null or contains invalid entries
     */
    public CharacterShop(Map<String, Integer> customCatalog) {
        if (customCatalog == null) {
            throw new IllegalArgumentException("customCatalog must not be null");
        }
        this.characterCatalog = new LinkedHashMap<>();
        this.characterCatalog.put(DEFAULT_CHARACTER, 0);
        for (Map.Entry<String, Integer> entry : customCatalog.entrySet()) {
            String id = entry.getKey();
            Integer cost = entry.getValue();
            if (id == null || id.isBlank() || cost == null || cost < 0) {
                throw new IllegalArgumentException("Invalid character entry: " + id);
            }
            this.characterCatalog.put(id.trim(), cost);
        }
    }

    /**
     * Returns an unmodifiable view of available characters and their point costs.
     *
     * @return map of character IDs to point costs
     */
    public Map<String, Integer> getCharacterCatalog() {
        return Collections.unmodifiableMap(characterCatalog);
    }

    /**
     * Returns the point cost of a given character.
     *
     * @param characterId unique character identifier
     * @return point cost of the character
     * @throws IllegalArgumentException if {@code characterId} is not in the catalog
     */
    public int getCharacterCost(String characterId) {
        String normalizedId = normalizeId(characterId);
        if (!characterCatalog.containsKey(normalizedId)) {
            throw new IllegalArgumentException("Unknown character: " + characterId);
        }
        return characterCatalog.get(normalizedId);
    }

    /**
     * Checks whether the player has already unlocked the given character.
     *
     * @param player target player profile
     * @param characterId unique character identifier
     * @return {@code true} if the character is unlocked for the player, {@code false} otherwise
     */
    public boolean isCharacterUnlocked(Player player, String characterId) {
        Objects.requireNonNull(player, "player must not be null");
        String normalizedId = normalizeId(characterId);
        return player.getUnlockedSkins().contains(normalizedId);
    }

    /**
     * Checks whether the player can purchase the specified character.
     *
     * @param player target player profile
     * @param characterId unique character identifier
     * @return {@code true} if the character exists, is not yet unlocked, and the player has enough points
     */
    public boolean canPurchase(Player player, String characterId) {
        Objects.requireNonNull(player, "player must not be null");
        String normalizedId = normalizeId(characterId);
        if (!characterCatalog.containsKey(normalizedId)) {
            return false;
        }
        if (isCharacterUnlocked(player, normalizedId)) {
            return false;
        }
        return player.getPoints() >= characterCatalog.get(normalizedId);
    }

    // AI assistance: helped structure validation checks, point deduction, and unlock list update.
    /**
     * Purchases a character for the player by deducting its point cost and unlocking it.
     *
     * @param player target player profile
     * @param characterId unique character identifier to purchase
     * @return {@code true} if the purchase succeeded; {@code false} if already unlocked or insufficient points
     * @throws IllegalArgumentException if {@code player} is null or {@code characterId} is unknown
     */
    public boolean purchaseCharacter(Player player, String characterId) {
        if (player == null) {
            throw new IllegalArgumentException("player must not be null");
        }
        String normalizedId = normalizeId(characterId);
        if (!characterCatalog.containsKey(normalizedId)) {
            throw new IllegalArgumentException("Unknown character: " + characterId);
        }
        if (isCharacterUnlocked(player, normalizedId)) {
            return false;
        }

        int cost = characterCatalog.get(normalizedId);
        if (player.getPoints() < cost) {
            return false;
        }

        player.setPoints(player.getPoints() - cost);
        List<String> updatedUnlocked = new ArrayList<>(player.getUnlockedSkins());
        updatedUnlocked.add(normalizedId);
        player.setUnlockedSkins(updatedUnlocked);
        return true;
    }

    // AI assistance: helped enforce ownership check before equipping so locked characters cannot be selected.
    /**
     * Selects and equips a character that is already equipped for the player.
     *
     * @param player target player profile
     * @param characterId unique character identifier to equip
     * @return {@code true} if the character was unlocked and equipped; {@code false} if locked
     * @throws IllegalArgumentException if {@code player} is null or {@code characterId} is unknown
     */
    public boolean selectCharacter(Player player, String characterId) {
        if (player == null) {
            throw new IllegalArgumentException("player must not be null");
        }
        String normalizedId = normalizeId(characterId);
        if (!characterCatalog.containsKey(normalizedId)) {
            throw new IllegalArgumentException("Unknown character: " + characterId);
        }
        if (!isCharacterUnlocked(player, normalizedId)) {
            return false;
        }

        player.setEquippedSkin(normalizedId);
        return true;
    }

    /**
     * Validates and trims a character identifier.
     *
     * @param characterId raw character identifier
     * @return trimmed character identifier
     * @throws IllegalArgumentException if {@code characterId} is null or blank
     */
    private String normalizeId(String characterId) {
        if (characterId == null || characterId.isBlank()) {
            throw new IllegalArgumentException("characterId must not be null or blank");
        }
        return characterId.trim();
    }
}