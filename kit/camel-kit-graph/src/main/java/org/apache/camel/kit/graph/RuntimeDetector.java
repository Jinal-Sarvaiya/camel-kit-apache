package org.apache.camel.kit.graph;

import org.apache.camel.kit.graph.model.GraphNode;
import org.apache.camel.kit.graph.model.NodeType;

public final class RuntimeDetector {

    private RuntimeDetector() {
    }

    public static String detect(ProjectGraph graph) {
        for (GraphNode artifact : graph.findByType(NodeType.MAVEN_ARTIFACT)) {
            String artifactId = artifact.properties().getOrDefault("artifactId", "");
            if (artifactId.startsWith("camel-spring-boot")) {
                return "spring-boot";
            }
            if (artifactId.startsWith("camel-quarkus")) {
                return "quarkus";
            }
            if ("camel-blueprint".equals(artifactId)) {
                return "karaf";
            }
        }
        return "main";
    }

    public static String findMavenProperty(ProjectGraph graph, String propertyName) {
        var node = graph.getNode("maven-property:" + propertyName);
        if (node != null) {
            String value = node.properties().get("value");
            if (value != null && !value.isEmpty() && !value.contains("${")) {
                return value;
            }
        }
        return null;
    }

    public static String findArtifactVersion(ProjectGraph graph, String groupId, String artifactId) {
        String nodeId = "maven:" + groupId + ":" + artifactId;
        var node = graph.getNode(nodeId);
        if (node != null) {
            String version = node.properties().get("version");
            if (version != null && !"managed".equals(version) && !"unknown".equals(version)
                    && !version.contains("${")) {
                return version;
            }
        }
        return null;
    }

    /**
     * Detect if the project uses Red Hat Fuse (6.x or 7.x).
     *
     * @param  graph Project graph
     * @return       true if Fuse BOM or Fuse-specific artifacts are present
     */
    public static boolean isFuseProject(ProjectGraph graph) {
        // Check for Fuse BOM in managed dependencies
        boolean hasFuseBom = graph.findByType(NodeType.MAVEN_ARTIFACT).stream()
                .anyMatch(node -> {
                    String groupId = node.properties().getOrDefault("groupId", "");
                    String artifactId = node.properties().getOrDefault("artifactId", "");
                    return ("org.jboss.redhat-fuse".equals(groupId) && "fuse-springboot-bom".equals(artifactId)) ||
                            ("org.jboss.fuse".equals(groupId) && artifactId.contains("bom")) ||
                            ("org.jboss.fuse.bom".equals(groupId));
                });

        if (hasFuseBom) {
            return true;
        }

        // Check for Fuse-specific Camel version qualifiers (redhat-* but not rh-camel-3.x)
        String camelVersion = findMavenProperty(graph, "camel.version");
        if (camelVersion == null) {
            camelVersion = findArtifactVersion(graph, "org.apache.camel", "camel-core");
        }

        return camelVersion != null &&
                camelVersion.contains("redhat") &&
                !camelVersion.contains("rh-camel-3"); // Exclude RH Camel 3.x (different product)
    }

    /**
     * Detect the Fuse version from BOM or Camel version qualifier.
     *
     * @param  graph Project graph
     * @return       Fuse version (e.g., "6.3", "7.11") or "unknown"
     */
    public static String detectFuseVersion(ProjectGraph graph) {
        // Check for explicit Fuse BOM version
        String fuseBomVersion = findArtifactVersion(graph, "org.jboss.redhat-fuse", "fuse-springboot-bom");
        if (fuseBomVersion != null) {
            return fuseBomVersion;
        }

        // Infer from Camel version: 2.x.redhat -> Fuse 6.x, 2.23+ -> Fuse 7.x
        String camelVersion = findMavenProperty(graph, "camel.version");
        if (camelVersion != null && camelVersion.contains("redhat")) {
            if (camelVersion.startsWith("2.23") || camelVersion.startsWith("2.24")) {
                return "7.x";
            } else if (camelVersion.startsWith("2.")) {
                return "6.x";
            }
        }

        return "unknown";
    }
}
