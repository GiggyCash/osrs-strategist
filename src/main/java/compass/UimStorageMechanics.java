package compass;
import static compass.Text.get;

import java.util.*;

/** Verified behavior classes for UIM storage; distinct systems never alias. */
public final class UimStorageMechanics
{
    private static final Set<StorageKind> ITEM_RETRIEVAL_SERVICES =
            EnumSet.of(StorageKind.HESPORI_ITEM_RETRIEVAL,
                    StorageKind.ZULRAH_ITEM_RETRIEVAL,
                    StorageKind.VOLCANIC_MINE_ITEM_RETRIEVAL);
    private static final Set<StorageKind> RESTRICTED_RETRIEVAL =
            EnumSet.of(StorageKind.LOOTING_BAG,
                    StorageKind.DEATH_STORAGE,
                    StorageKind.HESPORI_ITEM_RETRIEVAL,
                    StorageKind.ZULRAH_ITEM_RETRIEVAL,
                    StorageKind.VOLCANIC_MINE_ITEM_RETRIEVAL,
                    StorageKind.DEATHPILE);
    private static final IndexedCatalog<UimStorageMechanicProfile> PROFILES =
            new IndexedCatalog<>(
                    "/content/catalogs/uim-storage-mechanics.json",
                    UimStorageMechanicProfile[].class,
                    value -> value.capability == null
                            ? null : value.capability.name());

    static
    {
        if (PROFILES.values.size() != RESTRICTED_RETRIEVAL.size())
            throw new IllegalStateException("Invalid UIM catalog");
        for (StorageKind capability : RESTRICTED_RETRIEVAL)
        {
            UimStorageMechanicProfile profile =
                    PROFILES.indexed(capability.name());
            if (profile == null || profile.risk == null
                    || profile.source == null || profile.displayName == null
                    || profile.displayName.isEmpty()
                    || profile.recommendationEligible
                            != (capability != StorageKind.DEATH_STORAGE)
                    || profile.recommendationEligible
                            && !profile.hasCompleteRecommendationRules())
                throw new IllegalStateException(capability.name());
        }
    }

    private UimStorageMechanics() {}

    public static boolean isExactItemRetrievalService(
            StorageKind capability)
    {
        return capability != null
                && ITEM_RETRIEVAL_SERVICES.contains(capability);
    }

    public static boolean isDangerous(StorageKind capability)
    {
        return isExactItemRetrievalService(capability)
                || capability == StorageKind.DEATHPILE;
    }

    public static boolean isRestrictedRetrieval(StorageKind capability)
    {
        return capability != null && RESTRICTED_RETRIEVAL.contains(capability);
    }

    /** Generic death storage lacks the location-specific rules needed to act. */
    public static boolean isTooGenericToRecommend(StorageKind capability)
    {
        return capability == StorageKind.DEATH_STORAGE;
    }

    public static UimStorageMechanicProfile profile(
            StorageKind capability)
    {
        return capability == null ? null : PROFILES.indexed(capability.name());
    }

    public static String displayName(StorageKind capability)
    {
        if (capability == null) return "unknown storage";
        UimStorageMechanicProfile profile = profile(capability);
        if (profile != null) return profile.displayName;
        switch (capability)
        {
            case POH_COSTUME_ROOM:
                return get(1192);
            case POH_STORAGE:
                return get(1193);
            case STASH:
                return get(1194);
            default:
                return capability.name().toLowerCase().replace('_', ' ');
        }
    }
}
