package com.eduvault.unit.util;

import com.eduvault.service.AuthException;
import com.eduvault.util.MaterialStorage;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MaterialStorageTest {

    @TempDir
    Path tempDir;

    private MaterialStorage storage;

    @BeforeEach
    void setUp() {
        System.setProperty(MaterialStorage.PROP_UPLOAD_DIR, tempDir.toString());
        System.setProperty(MaterialStorage.PROP_MAX_BYTES, "1024");
        storage = new MaterialStorage();
    }

    @AfterEach
    void tearDown() {
        System.clearProperty(MaterialStorage.PROP_UPLOAD_DIR);
        System.clearProperty(MaterialStorage.PROP_MAX_BYTES);
    }

    @Test
    void storesValidPdfWithUuidNameAndComputesSha256() throws Exception {
        byte[] content = "%PDF-1.7 sample lecture notes".getBytes(StandardCharsets.UTF_8);
        Part part = mock(Part.class);
        when(part.getSubmittedFileName()).thenReturn("../../fakepath/Lecture Notes.pdf");
        when(part.getContentType()).thenReturn("application/pdf; charset=binary");
        when(part.getSize()).thenReturn((long) content.length);
        when(part.getInputStream()).thenReturn(new ByteArrayInputStream(content));

        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getRealPath("/")).thenReturn(tempDir.resolveSibling("webroot").toString());

        MaterialStorage.StoredFile stored = storage.storePart(part, ctx);
        assertNotNull(stored);
        assertTrue(stored.storedPath().endsWith(".pdf"));
        assertNotEquals("Lecture Notes.pdf", stored.storedPath());
        assertEquals("Lecture Notes.pdf", stored.originalFilename());
        assertEquals("application/pdf", stored.mimeType());
        assertEquals(content.length, stored.sizeBytes());
        assertEquals(64, stored.sha256().length());

        Path resolved = storage.resolveForDownload(stored.storedPath());
        assertArrayEquals(content, Files.readAllBytes(resolved));

        storage.deleteQuietly(stored.storedPath());
        assertFalse(Files.exists(resolved));
    }

    @Test
    void rejectsUploadDirectoryInsideWebRoot() {
        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getRealPath("/")).thenReturn(tempDir.toString());

        assertThrows(IllegalStateException.class, () -> storage.ensureSafeStorageLocation(ctx));
    }

    @Test
    void rejectsDisallowedExtensionMimeMismatchEmptyAndOversizedFiles() throws Exception {
        // Disallowed extension
        assertThrows(AuthException.class, () -> storage.storeStream(
                "payload.exe", "application/octet-stream", 10, new ByteArrayInputStream(new byte[10])));

        // Extension vs declared MIME mismatch
        assertThrows(AuthException.class, () -> storage.storeStream(
                "notes.pdf", "text/plain", 10, new ByteArrayInputStream(new byte[10])));

        // Empty stream
        assertThrows(AuthException.class, () -> storage.storeStream(
                "notes.txt", "text/plain", 5, new ByteArrayInputStream(new byte[0])));

        // Oversized stream (limit set to 1024) & verifies partial file is cleaned up
        byte[] tooBig = new byte[1500];
        assertThrows(AuthException.class, () -> storage.storeStream(
                "big.txt", "text/plain", 100, new ByteArrayInputStream(tooBig)));
        try (var files = Files.list(tempDir)) {
            assertEquals(0, files.count(), "Partial oversized file must be deleted");
        }
    }

    @Test
    void resolveForDownloadBlocksPathTraversalAndMissingFiles() {
        assertEquals(404, assertThrows(AuthException.class, () -> storage.resolveForDownload("")).status());
        assertEquals(400, assertThrows(AuthException.class, () -> storage.resolveForDownload("../etc/passwd")).status());
        assertEquals(400, assertThrows(AuthException.class, () -> storage.resolveForDownload("sub/file.pdf")).status());
        assertEquals(400, assertThrows(AuthException.class, () -> storage.resolveForDownload("sub\\file.pdf")).status());
        assertEquals(404, assertThrows(AuthException.class, () -> storage.resolveForDownload("missing.pdf")).status());
    }

    @Test
    void sanitizeDownloadFilenameStripsUnsafeCharactersAndTraversal() {
        assertEquals("Lecture 1_notes_.pdf", MaterialStorage.sanitizeDownloadFilename("C:\\temp\\Lecture 1<notes>.pdf"));
        assertEquals("1_notes_.pdf", MaterialStorage.sanitizeDownloadFilename("C:\\temp\\Lecture/1<notes>.pdf"));
        assertEquals("material", MaterialStorage.sanitizeDownloadFilename(".."));
        assertEquals("material", MaterialStorage.sanitizeDownloadFilename(null));
        assertTrue(MaterialStorage.sanitizeDownloadFilename("a".repeat(200) + ".pdf").length() <= 150);
    }
}
