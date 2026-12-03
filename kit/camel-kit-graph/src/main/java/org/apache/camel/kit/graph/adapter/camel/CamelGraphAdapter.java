package org.apache.camel.kit.graph.adapter.camel;

import java.util.Map;
import java.util.Optional;

import org.apache.camel.kit.graph.ProjectGraph;
import org.apache.camel.kit.graph.RuntimeDetector;
import org.apache.camel.kit.graph.model.*;

/**
 * Graph adapter for Apache Camel routes and components. Used by the Camel upgrade pack for 2.x→4.x and 3.x→4.x
 * migrations.
 *
 * This adapter uses the core Camel types (CAMEL_ROUTE, CAMEL_ENDPOINT, CAMEL_PROCESSOR) already owned by the core type
 * registry, rather than creating duplicate types.
 */
public final class CamelGraphAdapter implements GraphTypeAdapter {
    // Additional types not in core
    public static final NodeType BEAN = new NodeType("CAMEL_BEAN");
    public static final NodeType ROUTE_CONFIGURATION = new NodeType("CAMEL_ROUTE_CONFIGURATION");
    public static final EdgeType ROUTE_CONTAINS = new EdgeType("CAMEL_ROUTE_CONTAINS");
    public static final EdgeType CALLS_ROUTE = new EdgeType("CAMEL_CALLS_ROUTE");
    public static final EdgeType USES_BEAN = new EdgeType("CAMEL_USES_BEAN");

    @Override
    public Map<String, NodeType> nodeTypes() {
        // Reuse core types for route, endpoint, processor to avoid registry conflicts
        return Map.ofEntries(
                Map.entry("CAMEL_ROUTE", NodeType.CAMEL_ROUTE),
                Map.entry("CAMEL_ENDPOINT", NodeType.CAMEL_ENDPOINT),
                Map.entry("CAMEL_PROCESSOR", NodeType.CAMEL_PROCESSOR),
                Map.entry("CAMEL_BEAN", BEAN),
                Map.entry("CAMEL_ROUTE_CONFIGURATION", ROUTE_CONFIGURATION));
    }

    @Override
    public Map<String, EdgeType> edgeTypes() {
        return Map.ofEntries(
                Map.entry("CAMEL_ROUTE_CONTAINS", ROUTE_CONTAINS),
                Map.entry("CAMEL_CALLS_ROUTE", CALLS_ROUTE),
                Map.entry("CAMEL_USES_BEAN", USES_BEAN));
    }

    @Override
    public int summaryOrder() {
        return 0; // Default order
    }

    @Override
    public Optional<String> summarize(ProjectGraph graph) {
        int routes = graph.findByType(NodeType.CAMEL_ROUTE).size();
        if (routes > 0) {
            String camelVersion = RuntimeDetector.findArtifactVersion(graph, "org.apache.camel", "camel-core");
            if (camelVersion == null) {
                camelVersion = RuntimeDetector.findMavenProperty(graph, "camel.version");
            }
            return Optional.of("Apache Camel" + (camelVersion != null ? " " + camelVersion : "")
                               + " (" + routes + " routes)");
        }
        return Optional.empty();
    }
}
