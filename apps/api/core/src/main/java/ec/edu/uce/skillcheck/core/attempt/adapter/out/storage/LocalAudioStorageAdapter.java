package ec.edu.uce.skillcheck.core.attempt.adapter.out.storage;

import ec.edu.uce.skillcheck.core.attempt.application.AudioStorageException;
import ec.edu.uce.skillcheck.core.attempt.application.port.out.AudioStoragePort;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Stores audio on the local filesystem under {@code AUDIO_STORAGE_PATH}.
 *
 * <p>Every key is resolved against the base directory and must stay inside it, which blocks path
 * traversal even if a key is ever built from untrusted data.</p>
 */
@Component
public class LocalAudioStorageAdapter implements AudioStoragePort {

    private final Path baseDirectory;

    public LocalAudioStorageAdapter(
            @Value("${skillcheck.audio.storage-path:/data/audio}") String baseDirectory) {
        this.baseDirectory = Paths.get(baseDirectory).toAbsolutePath().normalize();
    }

    @Override
    public void store(String key, InputStream content, long size) {
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            Files.copy(content, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new AudioStorageException("The audio could not be stored.", ex);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException ex) {
            throw new AudioStorageException("The audio could not be deleted.", ex);
        }
    }

    /**
     * Resolves a key inside the base directory. Package-private so the traversal test can exercise it
     * directly without writing files.
     */
    Path resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("The storage key is required.");
        }
        Path target = baseDirectory.resolve(key).normalize();
        if (!target.startsWith(baseDirectory) || target.equals(baseDirectory)) {
            throw new IllegalArgumentException("The storage key is outside the storage root.");
        }
        return target;
    }
}
