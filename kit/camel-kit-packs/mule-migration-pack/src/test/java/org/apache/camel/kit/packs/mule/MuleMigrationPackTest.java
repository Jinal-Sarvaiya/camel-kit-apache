package org.apache.camel.kit.packs.mule;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.camel.kit.graph.ProjectGraph;
import org.apache.camel.kit.graph.adapter.mule.MuleGraphAdapter;
import org.apache.camel.kit.graph.model.GraphNode;
import org.apache.camel.kit.graph.model.NodeType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MuleMigrationPackTest {

    private MuleMigrationPack pack;

    @BeforeEach
    void setUp() {
        pack = new MuleMigrationPack();
    }

    @Test
    void detectSourceWithMuleFlow() {
        ProjectGraph graph = new ProjectGraph();
        graph.addNode(new GraphNode(
                "mule-flow:order-flow",
                MuleGraphAdapter.FLOW,
                Map.of("name", "order-flow")));

        assertEquals(0.5, pack.detectSource(graph));

        graph.addNode(new GraphNode(
                "maven-property:app.runtime",
                NodeType.CONFIG_PROPERTY,
                Map.of("name", "app.runtime", "value", "4.4.0")));

        assertEquals(1.0, pack.detectSource(graph));
    }

    @Test
    void detectVersionFromMuleProperty() {
        ProjectGraph graph = new ProjectGraph();
        graph.addNode(new GraphNode(
                "maven-property:app.runtime",
                NodeType.CONFIG_PROPERTY,
                Map.of("name", "app.runtime", "value", "4.4.0")));

        assertEquals(Optional.of("4.x"), pack.detectVersion(graph));
    }

    @Test
    void sourcePathsKeepMultipleMuleApplicationsDistinctButCollapseFoldersWithinOneApp() {
        ProjectGraph graph = new ProjectGraph();
        graph.addNode(pom("mule-a", "mule-a/pom.xml"));
        graph.addNode(pom("mule-b", "mule-b/pom.xml"));
        graph.addNode(new GraphNode(
                "mule-flow:a1", MuleGraphAdapter.FLOW,
                Map.of("name", "a1", "file", "mule-a/src/main/mule/a.xml")));
        graph.addNode(new GraphNode(
                "mule-flow:a2", MuleGraphAdapter.FLOW,
                Map.of("name", "a2", "file", "mule-a/src/main/mule/nested/b.xml")));
        graph.addNode(new GraphNode(
                "mule-flow:b", MuleGraphAdapter.FLOW,
                Map.of("name", "b", "file", "mule-b/src/main/mule/b.xml")));
        graph.addNode(new GraphNode(
                "camel-route:modern", NodeType.CAMEL_ROUTE,
                Map.of("id", "modern", "file", "modern/src/main/resources/routes.xml")));

        assertEquals(List.of(java.nio.file.Path.of("mule-a"), java.nio.file.Path.of("mule-b")),
                pack.detectSourcePaths(graph));
    }

    @Test
    void unrelatedMavenProjectDoesNotSplitAnUnownedMuleExport() {
        ProjectGraph graph = new ProjectGraph();
        graph.addNode(pom("modern", "modern/pom.xml"));
        graph.addNode(new GraphNode(
                "mule-flow:apps", MuleGraphAdapter.FLOW,
                Map.of("name", "apps", "file", "export/apps/flows.xml")));
        graph.addNode(new GraphNode(
                "mule-flow:jobs", MuleGraphAdapter.FLOW,
                Map.of("name", "jobs", "file", "export/jobs/flows.xml")));

        assertEquals(List.of(java.nio.file.Path.of("export")), pack.detectSourcePaths(graph));
    }

    private static GraphNode pom(String artifactId, String file) {
        return new GraphNode(
                "maven:com.example:" + artifactId, NodeType.MAVEN_ARTIFACT,
                Map.of("groupId", "com.example", "artifactId", artifactId, "version", "1.0",
                        "packaging", "jar", "file", file));
    }
}
