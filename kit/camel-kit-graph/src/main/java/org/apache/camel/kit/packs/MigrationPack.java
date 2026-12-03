package org.apache.camel.kit.packs;

import java.util.List;
import java.util.Optional;

import org.apache.camel.kit.graph.ProjectGraph;
import org.apache.camel.kit.graph.model.GraphTypeAdapter;
import org.apache.camel.kit.graph.parser.MigrationParser;

/**
 * Base interface for migration packs. Each migration family (Mule, BizTalk, Camel upgrade, Fuse) is responsible for: -
 * Source detection - Parser integrations - Graph adapters - Version-specific rules - Migration guides
 *
 * This architecture implements Issue #200: "Convert Mule, BizTalk, Camel upgrade and Fuse migrations into bundled
 * packs"
 */
public interface MigrationPack {

    /**
     * @return Unique identifier for this pack (e.g., "mule", "biztalk", "camel-upgrade", "fuse")
     */
    String packId();

    /**
     * @return Human-readable name (e.g., "MuleSoft Migration", "BizTalk Migration")
     */
    String displayName();

    /**
     * @return Version-specific variants this pack supports (e.g., ["3.x", "4.x"] for Mule)
     */
    List<String> supportedVersions();

    /**
     * Detect if this pack applies to the given project.
     *
     * @param  graph Project graph to analyze
     * @return       Detection confidence (0.0 = no evidence, 1.0 = definitive match)
     */
    double detectSource(ProjectGraph graph);

    /**
     * Get the graph adapter for this migration pack.
     *
     * @return Graph type adapter for this pack's node/edge types
     */
    GraphTypeAdapter getGraphAdapter();

    /**
     * Get parsers for this migration pack.
     *
     * @return List of parsers that can read this pack's source formats
     */
    List<MigrationParser> getParsers();

    /**
     * Get migration guides for this pack.
     *
     * @return List of guide resource paths
     */
    List<String> getMigrationGuides();

    /**
     * Whether this pack is enabled by default.
     *
     * @return true if should be active without explicit user selection
     */
    default boolean enabledByDefault() {
        return false;
    }

    /**
     * Get version-specific detection rules.
     *
     * @param  graph Project graph
     * @return       Detected version, if determinable
     */
    Optional<String> detectVersion(ProjectGraph graph);

    /**
     * Validate compatibility with other packs for mixed projects.
     *
     * @param  otherPack Another pack being considered
     * @return           true if these packs can coexist in the same migration
     */
    default boolean isCompatibleWith(MigrationPack otherPack) {
        return false; // By default, only one migration scope per run
    }
}
