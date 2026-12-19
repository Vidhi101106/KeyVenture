package ca.western.cs2212.keyventure.account;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for CharacterShop using JUnit 5.
 * AI Assistance Tool Used: Gemini
 * @author Vaishnarvee
 */
public class CharacterShopTest {

    private CharacterShop shop;
    private Player player;

    @BeforeAll
    public static void setUpClass() {
        System.out.println("setUpClass()");
    }

    @AfterAll
    public static void tearDownClass() {
        System.out.println("tearDownClass()");
    }

    @BeforeEach
    public void setUp() {
        System.out.println("setUp()");
        shop = new CharacterShop();
        player = new Player("VaishUser");
    }

    @AfterEach
    public void tearDown() {
        System.out.println("tearDown()");
    }

    /**
     * Checks that the default catalog contains expected characters, costs, and cannot be changed.
     */
    @Test
    public void testDefaultCatalogContentsAndUnmodifiable() {
        System.out.println("defaultCatalogContentsAndUnmodifiable");
        Map<String, Integer> catalog = shop.getCharacterCatalog();

        assertEquals(0, catalog.get(CharacterShop.DEFAULT_CHARACTER));
        assertEquals(100, catalog.get("knight"));
        assertEquals(250, catalog.get("mage"));
        assertEquals(400, catalog.get("ranger"));
        assertEquals(600, catalog.get("dragon"));
        assertThrows(UnsupportedOperationException.class, () -> {
            catalog.put("elf", 50);
        });
    }

    // AI assistance: helped write tests verifying custom catalog ID trimming and default starter inclusion.
    /**
     * Checks that a custom catalog trims character IDs and keeps the default starter character.
     */
    @Test
    public void testCustomCatalogTrimsIdsAndIncludesDefault() {
        System.out.println("customCatalogTrimsIdsAndIncludesDefault");
        Map<String, Integer> customCatalog = new LinkedHashMap<>();
        customCatalog.put("  phoenix  ", 300);
        customCatalog.put("ninja", 0);

        CharacterShop customShop = new CharacterShop(customCatalog);

        assertEquals(0, customShop.getCharacterCost(CharacterShop.DEFAULT_CHARACTER));
        assertEquals(300, customShop.getCharacterCost("phoenix"));
        assertEquals(0, customShop.getCharacterCost("ninja"));
    }

    /**
     * Checks that custom catalog construction rejects null maps and invalid entries.
     */
    @Test
    public void testCustomCatalogRejectsInvalidEntries() {
        System.out.println("customCatalogRejectsInvalidEntries");
        assertThrows(IllegalArgumentException.class, () -> {
            new CharacterShop(null);
        });

        Map<String, Integer> negativeCostMap = Map.of("knight", -10);
        assertThrows(IllegalArgumentException.class, () -> {
            new CharacterShop(negativeCostMap);
        });

        Map<String, Integer> blankIdMap = new LinkedHashMap<>();
        blankIdMap.put("   ", 50);
        assertThrows(IllegalArgumentException.class, () -> {
            new CharacterShop(blankIdMap);
        });
    }

    /**
     * Checks that getCharacterCost returns valid costs and throws for unknown, blank, or null IDs.
     */
    @Test
    public void testGetCharacterCostValidAndInvalid() {
        System.out.println("getCharacterCostValidAndInvalid");
        assertEquals(250, shop.getCharacterCost("mage"));
        assertThrows(IllegalArgumentException.class, () -> {
            shop.getCharacterCost("unknown");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            shop.getCharacterCost("  ");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            shop.getCharacterCost(null);
        });
    }

    // AI assistance: helped structure unlock and purchase-eligibility checks across point earned.
    /**
     * Checks unlock status and canPurchase behavior before and after earning/spending points.
     */
    @Test
    public void testUnlockStatusAndCanPurchase() {
        System.out.println("unlockStatusAndCanPurchase");
        assertTrue(shop.isCharacterUnlocked(player, CharacterShop.DEFAULT_CHARACTER));
        assertFalse(shop.isCharacterUnlocked(player, "knight"));
        assertFalse(shop.canPurchase(player, "knight"));

        player.setPoints(100);
        assertTrue(shop.canPurchase(player, "knight"));

        assertTrue(shop.purchaseCharacter(player, "knight"));
        assertFalse(shop.canPurchase(player, "knight"));
        assertTrue(shop.isCharacterUnlocked(player, "knight"));
    }

    /**
     * Checks that purchaseCharacter deducts points, trims the character ID, and unlocks the character.
     */
    @Test
    public void testPurchaseCharacterSuccess() {
        System.out.println("purchaseCharacterSuccess");
        player.setPoints(350);

        boolean purchased = shop.purchaseCharacter(player, "  mage  ");

        assertTrue(purchased);
        assertEquals(100, player.getPoints());
        assertTrue(shop.isCharacterUnlocked(player, "mage"));
        assertEquals(List.of("default", "mage"), player.getUnlockedSkins());
    }

    /**
     * Checks that purchaseCharacter returns false when points are insufficient or the character is already unlocked.
     */
    @Test
    public void testPurchaseCharacterInsufficientPointsOrDuplicate() {
        System.out.println("purchaseCharacterInsufficientPointsOrDuplicate");
        player.setPoints(50);
        assertFalse(shop.purchaseCharacter(player, "knight"));
        assertEquals(50, player.getPoints());
        assertFalse(shop.isCharacterUnlocked(player, "knight"));

        player.setPoints(200);
        assertTrue(shop.purchaseCharacter(player, "knight"));
        assertFalse(shop.purchaseCharacter(player, "knight"));
        assertEquals(100, player.getPoints());
    }

    /**
     * Checks that purchaseCharacter throws IllegalArgumentException for null player or unknown character.
     */
    @Test
    public void testPurchaseCharacterNullOrUnknownThrows() {
        System.out.println("purchaseCharacterNullOrUnknownThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            shop.purchaseCharacter(null, "knight");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            shop.purchaseCharacter(player, "golem");
        });
    }

    // AI assistance: helped write tests verifying locked characters cannot be equipped until purchased.
    /**
     * Checks that selectCharacter rejects locked characters and equips unlocked ones.
     */
    @Test
    public void testSelectCharacterOnlyWhenUnlocked() {
        System.out.println("selectCharacterOnlyWhenUnlocked");
        assertFalse(shop.selectCharacter(player, "knight"));
        assertEquals("default", player.getEquippedSkin());

        player.setPoints(150);
        assertTrue(shop.purchaseCharacter(player, "knight"));
        assertTrue(shop.selectCharacter(player, "knight"));
        assertEquals("knight", player.getEquippedSkin());
    }

    /**
     * Checks that selectCharacter throws IllegalArgumentException for null player or unknown character.
     */
    @Test
    public void testSelectCharacterNullOrUnknownThrows() {
        System.out.println("selectCharacterNullOrUnknownThrows");
        assertThrows(IllegalArgumentException.class, () -> {
            shop.selectCharacter(null, "default");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            shop.selectCharacter(player, "golem");
        });
    }
}