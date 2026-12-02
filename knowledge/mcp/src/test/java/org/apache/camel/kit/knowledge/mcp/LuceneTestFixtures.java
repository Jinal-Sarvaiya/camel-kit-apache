package org.apache.camel.kit.knowledge.mcp;

import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.StringField;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

/**
 * Shared test utilities for creating and reading minimal valid Lucene indexes for test fixtures.
 */
public final class LuceneTestFixtures {

    private LuceneTestFixtures() {
    }

    /**
     * Creates a minimal valid Lucene index with a marker field for test verification.
     *
     * @param indexDir directory to create the index in
     * @param marker   marker value to store in the index
     */
    public static void createMinimalIndex(Path indexDir, String marker) throws Exception {
        Files.createDirectories(indexDir);
        Directory directory = FSDirectory.open(indexDir);
        IndexWriterConfig config = new IndexWriterConfig();
        try (IndexWriter writer = new IndexWriter(directory, config)) {
            Document doc = new Document();
            doc.add(new StringField("marker", marker, Field.Store.YES));
            writer.addDocument(doc);
            writer.commit();
        }
        directory.close();
    }

    /**
     * Reads the marker field from a Lucene index for test verification.
     *
     * @param  indexDir directory containing the Lucene index
     * @return          the marker value
     */
    public static String readMarker(Path indexDir) throws Exception {
        Directory directory = FSDirectory.open(indexDir);
        try (DirectoryReader reader = DirectoryReader.open(directory)) {
            Document doc = reader.storedFields().document(0);
            return doc.get("marker");
        } finally {
            directory.close();
        }
    }
}
