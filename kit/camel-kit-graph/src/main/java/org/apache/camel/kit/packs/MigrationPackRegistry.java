package org.apache.camel.kit.packs;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Central registry for all migration packs.
 *
 * Implements the pack architecture from Issue #200: - Mule migration pack (enabled by default) - BizTalk migration pack
 * - Camel upgrade pack (2.x→4.x and 3.x→4.x) - Fuse migration pack (6.x and 7.x)
 *
 * Each pack manages its own: - Source detection - Parser integrations (registered through pack.yaml descriptors) -
 * Graph adapters - Version-specific rules - Migration guides
 *
 * Per maintainer review: Packs are registered through pack.yaml descriptors, not hardcoded here. The pack catalog
 * system loads them dynamically.
 */
public class MigrationPackRegistry {

    private static final List<MigrationPack> ALL_PACKS = new ArrayList<>();

    static {
        // TODO: Load packs dynamically via ServiceLoader or pack catalog
        // Per review feedback: register packs through pack.yaml descriptors,
        // not hardcoded instantiation
    }

    /**
     * Get all registered migration packs.
     *
     * @return Immutable list of all packs
     */
    public static List<MigrationPack> getAllPacks() {
        return List.copyOf(ALL_PACKS);
    }

    /**
     * Get packs that are enabled by default.
     *
     * @return List of default-enabled packs (currently just Mule per Issue #200)
     */
    public static List<MigrationPack> getDefaultPacks() {
        return ALL_PACKS.stream()
                .filter(MigrationPack::enabledByDefault)
                .toList();
    }

    /**
     * Find a pack by its ID.
     *
     * @param  packId Pack identifier (e.g., "mule", "biztalk", "camel-upgrade", "fuse")
     * @return        The pack, or empty if not found
     */
    public static Optional<MigrationPack> findById(String packId) {
        return ALL_PACKS.stream()
                .filter(pack -> pack.packId().equals(packId))
                .findFirst();
    }

    /**
     * Get list of valid pack IDs for --source-platform option.
     *
     * @return List of valid values: ["auto", "mule", "biztalk", "camel-upgrade", "fuse"]
     */
    public static List<String> getValidPackIds() {
        List<String> ids = new ArrayList<>();
        ids.add("auto"); // Auto-detection mode
        ALL_PACKS.forEach(pack -> ids.add(pack.packId()));
        return ids;
    }

    /**
     * Create a pack selector with all registered packs.
     *
     * @return New selector instance
     */
    public static MigrationPackSelector createSelector() {
        return new MigrationPackSelector(ALL_PACKS);
    }
}
