/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.spigot.store.inventories;

import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.servers.SnkServerType;
import eu.snk.api.ui.CustomGUI;
import eu.snk.api.ui.inventory.InteractInventory;
import eu.snk.api.utils.CustomItemStack;
import eu.snk.api.utils.TimerUtils;
import eu.snk.spigot.CoreSpigot;
import eu.snk.spigot.store.StoreOffer;
import eu.snk.spigot.store.offers.BoosterOffers;
import eu.snk.spigot.store.offers.BoxOffers;
import eu.snk.spigot.store.offers.CosmeticsOffers;
import eu.snk.spigot.store.offers.OfferEnum;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Menu of the purchases of the player, which he can use, and history of his purchases. */
public class CollectibleInventory extends CustomGUI {
    private static final long NUM_HUNDRED_NANOS_IN_A_SECOND = 10_000_000L;

    private static final long NUM_HUNDRED_NANOS_FROM_UUID_EPOCH_TO_UNIX_EPOCH = 122_192_928_000_000_000L;

    private static final int[] paneSlots = new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8};
    private static final int HISTORY_PAGE_SIZE = 10;

    private final int historyPage;
    private final int page;

    /** Open the first page. */
    public CollectibleInventory() {
        this(0, 0);
    }

    /**
     * Open a page.
     *
     * @param historyPage page of the history, from 0
     * @param page page of the purchases, from 0
     */
    public CollectibleInventory(int historyPage, int page) {
        super(6, Lang.get("purchases.title", "page", page + 1));

        this.historyPage = historyPage;
        this.page = page;
    }

    @Override
    public void openGui(Player player) {
        if (!isGameServer()) {
            player.sendMessage(Lang.get("command.game-server-only"));
            return;
        }

        super.openGui(player);
    }

    @Override
    protected void buildGui(SnkPlayer snkPlayer, InteractInventory inventory) {
        CustomItemStack pane = new CustomItemStack(Material.GRAY_STAINED_GLASS_PANE);
        for (int slot : paneSlots) {
            inventory.setItem(slot, pane);
        }

        inventory.setItem(0,
                new CustomItemStack(Material.PAPER)
                        .setName(Lang.get("purchases.back"))
                        .setTexture(8)
                        .setAction(player -> new StoreInventory().openGui(player)));

        Map<String, Object> storeData = snkPlayer.getStoreData();
        if (storeData == null) {
            inventory.setItem(4, new CustomItemStack(Material.BARRIER).setName(Lang.get("purchases.none")));
            return;
        }

        List<Collectible> history = readHistory(storeData);

        inventory.setItem(4, createHistoryIcon(history));
        this.addOffers(snkPlayer, inventory, history);
    }

    /**
     * Read the purchases of a player, from the most recent to the oldest.
     */
    private static List<Collectible> readHistory(Map<String, Object> storeData) {
        Instant now = Instant.now();

        return storeData.entrySet()
                .stream()
                .filter(entry -> !entry.getKey().equals("nextDropRewards"))
                .map(entry -> {
                    // name£uuid
                    String[] args = entry.getKey().split("£");
                    UUID uuid = UUID.fromString(args[1]);

                    return new Collectible(entry.getKey(), args[0], StoreOffer.getDisplayNameFromRaw(args[0]), uuid.timestamp(), uuid,
                            (Boolean) entry.getValue(), Duration.between(toInstant(uuid), now));
                })
                .sorted(Comparator.comparingLong(Collectible::timestamp).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Read the date of a purchase from its time based uuid.
     */
    private static Instant toInstant(UUID uuid) {
        long hundredNanosSinceUnixEpoch = uuid.timestamp() - NUM_HUNDRED_NANOS_FROM_UUID_EPOCH_TO_UNIX_EPOCH;
        long secondsSinceUnixEpoch = hundredNanosSinceUnixEpoch / NUM_HUNDRED_NANOS_IN_A_SECOND;
        long nanoAdjustment = (hundredNanosSinceUnixEpoch % NUM_HUNDRED_NANOS_IN_A_SECOND) * 100;

        return Instant.ofEpochSecond(secondsSinceUnixEpoch, nanoAdjustment);
    }

    private static String formatAge(Collectible collectible) {
        return TimerUtils.getTimeCooldown(Math.toIntExact(collectible.duration().toSeconds()));
    }

    private CustomItemStack createHistoryIcon(List<Collectible> history) {
        StringBuilder lines = new StringBuilder();
        if (historyPage > 0) {
            lines.append(Lang.get("purchases.history.previous"));
        }

        int start = historyPage * HISTORY_PAGE_SIZE;
        int end = Math.min(start + HISTORY_PAGE_SIZE, history.size());

        for (int i = start; i < end; i++) {
            Collectible collectible = history.get(i);

            lines.append(Lang.get("purchases.history.offer"))
                    .append(collectible.offerEnum().getDisplayName())
                    .append(Lang.get("purchases.history.elapsed"))
                    .append(formatAge(collectible))
                    .append(collectible.available() ? "" : Lang.get("purchases.history.used"))
                    .append("\n");
        }

        boolean hasNextPage = history.size() > end;
        if (hasNextPage) {
            lines.append(Lang.get("purchases.history.next"));
        }

        return new CustomItemStack(Material.PAPER)
                .setName(Lang.get("purchases.history.name"))
                .setLore(Lang.get("purchases.history.description", "purchases", lines))
                .setAction((player, clickType) -> {
                    boolean isPrevious = clickType == ClickType.RIGHT;

                    if (isPrevious ? historyPage > 0 : hasNextPage) {
                        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);
                        new CollectibleInventory(historyPage + (isPrevious ? -1 : 1), page).openGui(player);
                    } else {
                        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                    }
                });
    }

    /**
     * Add the purchases which can still be used.
     */
    private void addOffers(SnkPlayer snkPlayer, InteractInventory inventory, List<Collectible> history) {
        // The first and the last lines contain the buttons
        int pageSize = inventory.getSize() - 2 * 9;

        List<Collectible> available = history.stream()
                                              .filter(Collectible::available)
                                              // The offer may have been removed from the store
                                              .filter(collectible -> collectible.offerEnum().getOffer() != null)
                                              .collect(Collectors.toList());

        int start = page * pageSize;
        int end = Math.min(start + pageSize, available.size());

        for (int i = start; i < end; i++) {
            inventory.setItem(9 + i - start, createOfferIcon(snkPlayer, available.get(i)));
        }

        if (page > 0) {
            inventory.setItem(inventory.getSize() - 2,
                    new CustomItemStack(Material.ARROW)
                            .setName(Lang.get("menu.previous-page"))
                            .setAction(player -> new CollectibleInventory(historyPage, page - 1).openGui(player)));
        }

        if (available.size() > end) {
            inventory.setItem(inventory.getSize() - 1,
                    new CustomItemStack(Material.ARROW)
                            .setName(Lang.get("menu.next-page"))
                            .setAction(player -> new CollectibleInventory(historyPage, page + 1).openGui(player)));
        }
    }

    private static CustomItemStack createOfferIcon(SnkPlayer snkPlayer, Collectible collectible) {
        StoreOffer offer = collectible.offerEnum().getOffer();

        CustomItemStack icon =
                offer.getAsItem(snkPlayer)
                        .setLore(Lang.get("purchases.offer.description", "description", offer.getLore(), "elapsed", formatAge(collectible)))
                        .setAction(player -> {
                            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 1, 1);

                            if (!isGameServer()) {
                                player.sendMessage(Lang.get("purchases.offer.not-here"));
                                player.closeInventory();
                                return;
                            }

                            if (offer.onActive(player, snkPlayer) && offer.getStoreOfferType().isUsage()) {
                                snkPlayer.setStoreData(collectible.raw(), false);
                            }
                        });

        if (offer instanceof BoosterOffers) {
            icon.setLoreAction(Lang.get("purchases.offer.actions.booster"));
        } else if (offer instanceof BoxOffers) {
            icon.addLineToLore(Lang.get("purchases.offer.space-1"));
            icon.addLineToLore(Lang.get("purchases.offer.space-2"));
            icon.setLoreAction(Lang.get("purchases.offer.actions.chest"));
        } else if (offer instanceof CosmeticsOffers) {
            icon.setLoreAction(Lang.get("purchases.offer.actions.cosmetic"));
        }

        return icon;
    }

    private static boolean isGameServer() {
        SnkServerType serverType = CoreSpigot.getInstance().getServerType();

        return serverType == SnkServerType.MAIN || serverType == SnkServerType.DEV;
    }

    /**
     * Purchase of a player.
     *
     * @param raw key of the purchase in the store data
     * @param name name of the offer, saved in the database
     * @param offerEnum offer bought by the player
     * @param timestamp date of the purchase given by its id, in units of 100 nanoseconds since 1582
     * @param uuid unique id of the purchase
     * @param duration time elapsed since the purchase
     * @param available false if the purchase has already been used
     */
    public record
            Collectible(String raw, String name, OfferEnum offerEnum, long timestamp, UUID uuid, boolean available, Duration duration) {}
}
