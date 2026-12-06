package com.eduvault.util;

import com.eduvault.service.AuthException;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Local disk storage for uploaded material files, outside the servlet web root.
 * Configuration order: Java system property -> environment variable -> default under user.home.
 */
public class MaterialStorage {
    public static final String PROP_UPLOAD_DIR = "eduvault.upload.dir";
    public static final String ENV_UPLOAD_DIR = "EDUVAULT_UPLOAD_DIR";
    public static final String PROP_MAX_BYTES = "eduvault.upload.maxBytes";
    public static final String ENV_MAX_BYTES = "EDUVAULT_MAX_UPLOAD_BYTES";
    public static final long DEFAULT_MAX_BYTES = 25L * 1024L * 1024L;

    private static final Map<String, Set<String>> ALLOWED = Map.ofEntries(
            Map.entry("pdf", Set.of("application/pdf")),
            Map.entry("doc", Set.of("application/msword")),
            Map.entry("docx", Set.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document")),
            Map.entry("ppt", Set.of("application/vnd.ms-powerpoint")),
            Map.entry("pptx", Set.of("application/vnd.openxmlformats-officedocument.presentationml.presentation")),
            Map.entry("xls", Set.of("application/vnd.ms-excel")),
            Map.entry("xlsx", Set.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")),
            Map.entry("txt", Set.of("text/plain")),
            Map.entry("md", Set.of("text/markdown", "text/x-markdown", "text/plain")),
            Map.entry("zip", Set.of("application/zip", "application/x-zip-compressed", "multipart/x-zip")),
            Map.entry("png", Set.of("image/png")),
            Map.entry("jpg", Set.of("image/jpeg", "image/pjpeg")),
            Map.entry("jpeg", Set.of("image/jpeg", "image/pjpeg"))
    );

    public record StoredFile(
            String storedPath,
            String originalFilename,
            String mimeType,
            long sizeBytes,
            String sha256) {
    }

    public Path baseDirectory() {
        String raw = System.getProperty(PROP_UPLOAD_DIR);
        if (raw == null || raw.isBlank()) {
            raw = System.getenv(ENV_UPLOAD_DIR);
        }
        if (raw == null || raw.isBlank()) {
            return Paths.get(System.getProperty("user.home"), "eduvault-data", "materials")
                    .toAbsolutePath().normalize();
        }
        return Paths.get(raw.strip()).toAbsolutePath().normalize();
    }

    public long maxFileSizeBytes() {
        String raw = System.getProperty(PROP_MAX_BYTES);
        if (raw == null || raw.isBlank()) {
            raw = System.getenv(ENV_MAX_BYTES);
        }
        if (raw != null && !raw.isBlank()) {
            try {
                long parsed = Long.parseLong(raw.strip());
                if (parsed > 0) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // fall back to default
            }
        }
        return DEFAULT_MAX_BYTES;
    }

    public void ensureSafeStorageLocation(ServletContext context) {
        Path base = baseDirectory();
        if (context != null) {
            String realRoot = context.getRealPath("/");
            if (realRoot != null && !realRoot.isBlank()) {
                Path webRoot = Paths.get(realRoot).toAbsolutePath().normalize();
                if (base.startsWith(webRoot)) {
                    throw new IllegalStateException("Upload directory must be outside the web application root.");
                }
            }
        }
    }

    public StoredFile storePart(Part part, ServletContext context) throws IOException {
        if (part == null || part.getSize() == 0) {
            return null;
        }
        ensureSafeStorageLocation(context);
        return storeStream(part.getSubmittedFileName(), part.getContentType(), part.getSize(), part.getInputStream());
    }

    /**
     * Validates extension/MIME/size, streams bytes to a UUID filename while computing SHA-256,
     * and deletes partial files if validation or I/O fails.
     */
    public StoredFile storeStream(String submittedName, String declaredMime, long declaredSize, InputStream in)
            throws IOException {
        String safeOriginal = extractBasename(submittedName);
        if (safeOriginal.isEmpty()) {
            throw new AuthException("Uploaded file name is missing.");
        }
        String ext = extensionOf(safeOriginal);
        Set<String> allowedMimes = ALLOWED.get(ext);
        if (allowedMimes == null) {
            throw new AuthException("Unsupported file type '." + ext + "'. Allowed: pdf, doc, docx, ppt, pptx, xls, xlsx, txt, md, zip, png, jpg, jpeg.");
        }
        String cleanMime = normalizeMime(declaredMime);
        if (cleanMime.isEmpty() || !allowedMimes.contains(cleanMime)) {
            throw new AuthException("File extension '." + ext + "' does not match its declared MIME type (" + (cleanMime.isEmpty() ? "missing" : cleanMime) + ").");
        }

        long maxBytes = maxFileSizeBytes();
        if (declaredSize > maxBytes) {
            throw new AuthException("File exceeds maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB.");
        }

        Path base = baseDirectory();
        Files.createDirectories(base);
        String randomName = UUID.randomUUID() + "." + ext;
        Path target = base.resolve(randomName).normalize();
        if (!target.getParent().equals(base)) {
            throw new AuthException("Invalid storage path.");
        }

        boolean success = false;
        long total = 0L;
        String sha256;
        try (InputStream stream = in; OutputStream out = Files.newOutputStream(target)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            int read;
            while ((read = stream.read(buf)) != -1) {
                total += read;
                if (total > maxBytes) {
                    throw new AuthException("File exceeds maximum allowed size of " + (maxBytes / (1024 * 1024)) + " MB.");
                }
                md.update(buf, 0, read);
                out.write(buf, 0, read);
            }
            if (total == 0) {
                throw new AuthException("Uploaded file is empty.");
            }
            sha256 = HexFormat.of().formatHex(md.digest());
            success = true;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        } finally {
            if (!success) {
                Files.deleteIfExists(target);
            }
        }
        return new StoredFile(randomName, safeOriginal, cleanMime, total, sha256);
    }

    /** Resolves a stored filename safely within baseDirectory, refusing any path traversal. */
    public Path resolveForDownload(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            throw new AuthException("This material does not have a stored file.", 404);
        }
        String trimmed = storedPath.strip();
        if (trimmed.contains("..") || trimmed.contains("/") || trimmed.contains("\\")) {
            throw new AuthException("Invalid stored file path.", 400);
        }
        Path base = baseDirectory();
        Path resolved = base.resolve(trimmed).normalize();
        if (!resolved.startsWith(base) || !resolved.getParent().equals(base) || !Files.isRegularFile(resolved)) {
            throw new AuthException("Requested file could not be found.", 404);
        }
        return resolved;
    }

    public void deleteQuietly(String storedPath) {
        if (storedPath == null || storedPath.isBlank()) {
            return;
        }
        String trimmed = storedPath.strip();
        if (trimmed.contains("..") || trimmed.contains("/") || trimmed.contains("\\")) {
            return;
        }
        Path base = baseDirectory();
        Path target = base.resolve(trimmed).normalize();
        if (target.startsWith(base) && target.getParent().equals(base)) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException ignored) {
                // best effort cleanup
            }
        }
    }

    public static String sanitizeDownloadFilename(String rawName) {
        String base = extractBasename(rawName);
        if (base.isEmpty()) {
            return "material";
        }
        String sanitized = base.replaceAll("[^A-Za-z0-9._ -]", "_").strip();
        if (sanitized.isEmpty() || ".".equals(sanitized) || "..".equals(sanitized)) {
            return "material";
        }
        return sanitized.length() > 150 ? sanitized.substring(0, 150) : sanitized;
    }

    private static String extractBasename(String name) {
        if (name == null) {
            return "";
        }
        String normalized = name.replace('\\', '/');
        int idx = normalized.lastIndexOf('/');
        String base = idx >= 0 ? normalized.substring(idx + 1) : normalized;
        return base.strip();
    }

    private static String extensionOf(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot <= 0 || dot == filename.length() - 1) {
            return "";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static String normalizeMime(String mime) {
        if (mime == null) {
            return "";
        }
        int semi = mime.indexOf(';');
        String base = semi >= 0 ? mime.substring(0, semi) : mime;
        return base.strip().toLowerCase(Locale.ROOT);
    }
}
