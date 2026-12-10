package ec.edu.uce.skillcheck.core.attempt.adapter.out.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalAudioStorageAdapterTest {

    @TempDir
    Path tempDir;

    @Test
    void storesAndDeletesInsideTheBaseDirectory() throws Exception {
        LocalAudioStorageAdapter adapter = new LocalAudioStorageAdapter(tempDir.toString());
        byte[] audio = {1, 2, 3, 4, 5};

        adapter.store("attempts/user-1/attempt.webm", new ByteArrayInputStream(audio), audio.length);

        Path stored = tempDir.resolve("attempts/user-1/attempt.webm");
        assertThat(stored).exists();
        assertThat(Files.readAllBytes(stored)).isEqualTo(audio);

        adapter.delete("attempts/user-1/attempt.webm");
        assertThat(stored).doesNotExist();
    }

    @Test
    void rejectsPathTraversal() {
        LocalAudioStorageAdapter adapter = new LocalAudioStorageAdapter(tempDir.toString());

        assertThatThrownBy(() -> adapter.store("../escape.webm", new ByteArrayInputStream(new byte[1]), 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> adapter.resolve("attempts/../../escape.webm"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAbsoluteKeys() {
        LocalAudioStorageAdapter adapter = new LocalAudioStorageAdapter(tempDir.toString());

        assertThatThrownBy(() -> adapter.resolve(tempDir.getParent().resolve("outside.webm").toString()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> adapter.resolve(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
