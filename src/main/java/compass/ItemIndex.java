package compass;
import lombok.*;
import static java.lang.Math.*;
import static compass.Text.get;

import java.util.*;
import java.util.function.*;


/**
 * Read-only item ownership queries over the evidence Compass has actually
 * observed for the current character.
 *
 * <p>Unknown storage is never treated as empty. Callers can choose whether GIM
 * group storage is usable, and UIM callers can explicitly exclude unsafe death
 * and looting-bag storage from immediately usable supply checks.</p>
 */
@RequiredArgsConstructor
public final class ItemIndex
{
    private final GameData data;
    private final boolean useGroupStorage;


    public boolean has(String... names)
    {
        return quantity(names) > 0;
    }

    /** Resolves an item requirement against the mode-safe observed containers. */
    public EvidenceCheck check(ResourceRequirement need)
    {
        var observed = quantity(need.getItemIds());
        if (observed >= need.getRequiredQuantity())
            return new EvidenceCheck(need.id, need.getLabel(),
                    RequirementState.VERIFIED, get(1435) + observed
                    + (accountMode().isUltimateIronman()
                            ? get(703) : get(704)
                            + (usesGroupStorage() ? get(1436) : ".")));
        if (accountMode().isUltimateIronman())
        {
            var restricted = restrictedQuantity(need.getItemIds());
            if (observed + restricted >= need.getRequiredQuantity())
                return checkNeeded(need, get(705));
            boolean knownStorage = data != null && data.storage() != null
                    && !data.storage().getObservedContents().isEmpty();
            return checkNeeded(need, knownStorage
                    ? "Only " + observed + get(706)
                            + need.getRequiredQuantity() + "."
                    : get(1437) + observed + get(707));
        }
        if (!bankObserved())
            return checkNeeded(need, get(1437) + observed
                    + get(1438));
        return checkNeeded(need, "Only " + observed + get(1439)
                + need.getRequiredQuantity() + ".");
    }

    /** Reviewed identity wins over a display label; legacy requirements retain name lookup. */
    int quantity(MethodInput need)
    {
        return need.itemId > 0 ? quantity(need.itemId) : quantity(need.getName());
    }

    int restrictedQuantity(MethodInput need)
    {
        return need.itemId > 0 ? restrictedQuantity(need.itemId) : restrictedQuantity(need.getName());
    }

    public int quantity(int... itemIds)
    {
        if (itemIds == null) return 0;
        return total(items(false), values -> quantityIn(values, itemIds));
    }

    public int restrictedQuantity(int... itemIds)
    {
        if (itemIds == null) return 0;
        return total(items(true), values -> quantityIn(values, itemIds));
    }

    private EvidenceCheck checkNeeded(ResourceRequirement need, String evidence)
    {
        return new EvidenceCheck(need.id, need.getLabel(),
                RequirementState.CHECK_NEEDED, evidence);
    }

    private boolean usesGroupStorage()
    {
        return useGroupStorage && accountMode().isGroupIronman()
                && data != null && data.groupStorage() != null
                && data.groupStorage().isObserved();
    }

    /**
     * Returns only items that can be treated as directly usable by the current
     * recommendation. For UIM this intentionally excludes the normal bank,
     * looting bag, death storage, and deathpiles.
     */
    public int quantity(String... names)
    {
        if (names == null) return 0;
        return total(items(false), values -> quantityIn(values, names));
    }

    /**
     * Returns observed UIM items that exist but should not silently satisfy a
     * normal recommendation because accessing them requires a retrieval plan.
     */
    public int restrictedQuantity(String... names)
    {
        if (names == null) return 0;
        return total(items(true), values -> quantityIn(values, names));
    }

    public int quantityMatching(ItemRequirementClass itemClass,
            Iterable<String> excludedNames)
    {
        if (itemClass == null) return 0;
        return total(items(false), values ->
                quantityMatching(values, itemClass, excludedNames));
    }

    public int restrictedQuantityMatching(ItemRequirementClass itemClass,
            Iterable<String> excludedNames)
    {
        if (itemClass == null) return 0;
        return total(items(true), values ->
                quantityMatching(values, itemClass, excludedNames));
    }

    /** Highest-ranked observed usable item name, or null when none match. */
    public String bestName(ToIntFunction<String> rank)
    {
        return bestName(rank, items(false));
    }

    public String bestInventoryName(ToIntFunction<String> rank)
    {
        return data == null || !observed(data.inventory()) ? null
                : bestName(rank, Collections.singletonList(data.inventory().getItems()));
    }

    private static String bestName(ToIntFunction<String> rank,
            List<Iterable<ItemState>> sources)
    {
        String best = null;
        int bestRank = 0;
        for (Iterable<ItemState> items : sources)
            if (items != null) for (ItemState item : items)
            {
                if (item == null || item.isNoted() || item.quantity <= 0) continue;
                int value = rank.applyAsInt(Names.lower(item.getName()));
                if (value > bestRank) { bestRank = value; best = item.getName(); }
            }
        return best;
    }

    public int equippedQuantityMatching(ItemRequirementClass itemClass,
            Iterable<String> excludedNames)
    {
        return data == null || !observed(data.equipment()) ? 0
                : quantityMatching(data.equipment().getEquippedItems(),
                        itemClass, excludedNames);
    }

    /** True only when one of the names is currently equipped. */
    public boolean equipped(String... names)
    {
        return equippedQuantity(names) > 0;
    }

    /** Returns the observed stack quantity in equipped slots. */
    public int equippedQuantity(String... names)
    {
        return data == null || !observed(data.equipment()) ? 0
                : quantityIn(data.equipment().getEquippedItems(), names);
    }

    public int inventoryQuantity(String... names)
    {
        return data == null || !observed(data.inventory()) ? 0
                : quantityIn(data.inventory().getItems(), names);
    }

    /** Observed conventional-bank quantity; UIM bank payloads are never usable evidence. */
    public int bankQuantity(String... names)
    {
        return !bankObserved() ? 0 : quantityIn(data.bank().getItems(), names);
    }

    /** Quantity in opted-in, freshly observed GIM Group Storage. */
    public int groupStorageQuantity(String... names)
    {
        return !usesGroupStorage() ? 0
                : quantityIn(data.groupStorage().getItems(), names);
    }

    public int inventoryQuantityMatching(ItemRequirementClass itemClass,
            Iterable<String> excludedNames)
    {
        return data == null || !observed(data.inventory()) ? 0
                : quantityMatching(data.inventory().getItems(), itemClass, excludedNames);
    }

    private static boolean observed(ItemsState items)
    {
        return items != null && items.isObserved();
    }

    public boolean bankObserved()
    {
        return data != null && data.account() != null
                && !accountMode().isUltimateIronman()
                && observed(data.bank());
    }

    /**
     * True only when the mode's ordinary directly-usable ownership surface has
     * been observed. UIM has no conventional bank, so a complete inventory and
     * equipment snapshot replaces bank evidence; account mode alone never
     * proves an empty inventory.
     */
    public boolean primaryOwnershipObserved()
    {
        if (data == null || data.account() == null) return false;
        if (!observed(data.inventory()) || !observed(data.equipment()))
            return false;
        if (accountMode().isUltimateIronman())
            return true;
        return bankObserved();
    }

    /** Includes opted-in GIM Group Storage in the known ownership boundary. */
    public boolean usableOwnershipObserved()
    {
        if (!primaryOwnershipObserved()) return false;
        var mode = accountMode();
        return !mode.isGroupIronman() || !useGroupStorage
                || groupStorageObserved();
    }

    /**
     * Evidence boundary for consumed resources, which never counts equipment
     * but still must include every enabled ordinary resource container.
     */
    public boolean resourceContainersObserved()
    {
        if (data == null || data.account() == null
                || !observed(data.inventory())) return false;
        var mode = accountMode();
        if (mode.isUltimateIronman()) return true;
        if (!bankObserved()) return false;
        return !mode.isGroupIronman() || !useGroupStorage
                || groupStorageObserved();
    }

    public boolean groupStorageObserved()
    {
        return data != null && data.groupStorage() != null
                && data.groupStorage().isObserved();
    }

    private AccountMode accountMode()
    {
        return AccountMode.from(data);
    }

    private List<Iterable<ItemState>> items(boolean restricted)
    {
        List<Iterable<ItemState>> result = new ArrayList<>();
        if (data == null) return result;
        var mode = accountMode();
        if (!restricted)
        {
            if (observed(data.inventory())) result.add(data.inventory().getItems());
            if (observed(data.equipment())) result.add(data.equipment().getEquippedItems());
            if (!mode.isUltimateIronman() && observed(data.bank()))
                result.add(data.bank().getItems());
            if (usesGroupStorage()) result.add(data.groupStorage().getItems());
        }
        if (data.storage() != null)
            for (Map.Entry<StorageKind, List<ItemState>> entry
                    : data.storage().getObservedContents().entrySet())
                // UIM storage is partitioned into usable and retrieval-only evidence.
                if (data.storage().verified(entry.getKey())
                        && restricted == (mode.isUltimateIronman()
                        && isRestrictedUimStorage(entry.getKey())))
                    result.add(entry.getValue());
        return result;
    }

    private static boolean isRestrictedUimStorage(StorageKind capability)
    {
        return UimStorageMechanics.isRestrictedRetrieval(capability);
    }

    private static int quantityIn(
            Iterable<ItemState> items,
            String... names)
    {
        if (items == null) return 0;
        var total = 0;
        for (ItemState item : items)
        {
            if (item == null || item.isNoted() || item.getName() == null) continue;
            var actual = Names.lower(item.getName());
            for (String name : names)
            {
                if (name != null && actual.equals(Names.lower(name)))
                {
                    total = safeAdd(total, max(0, item.quantity));
                    break;
                }
            }
        }
        return total;
    }

    private static int quantityIn(Iterable<ItemState> items, int... ids)
    {
        if (items == null) return 0;
        var total = 0;
        for (ItemState item : items)
            if (item != null && !item.isNoted())
                for (int id : ids)
                    if (item.itemId == id)
                    {
                        total = safeAdd(total, max(0, item.quantity));
                        break;
                    }
        return total;
    }

    private static int quantityMatching(Iterable<ItemState> items,
            ItemRequirementClass itemClass, Iterable<String> excludedNames)
    {
        if (items == null || itemClass == null) return 0;
        var total = 0;
        for (ItemState item : items)
        {
            if (item == null || item.isNoted() || item.getName() == null
                    || !itemClass.matches(item.getName())
                    || excluded(item.getName(), excludedNames)) continue;
            total = safeAdd(total, max(0, item.quantity));
        }
        return total;
    }

    private static boolean excluded(String itemName, Iterable<String> excludedNames)
    {
        if (itemName == null || excludedNames == null) return false;
        var actual = Names.lower(itemName);
        for (String excluded : excludedNames)
            if (excluded != null && actual.equals(Names.lower(excluded))) return true;
        return false;
    }

    private static int total(List<Iterable<ItemState>> sources,
            ToIntFunction<Iterable<ItemState>> quantity)
    {
        var total = 0;
        for (Iterable<ItemState> items : sources)
            total = safeAdd(total, quantity.applyAsInt(items));
        return total;
    }

    private static int safeAdd(int a, int b)
    {
        if (a >= Integer.MAX_VALUE - b) return Integer.MAX_VALUE;
        return a + b;
    }

}
