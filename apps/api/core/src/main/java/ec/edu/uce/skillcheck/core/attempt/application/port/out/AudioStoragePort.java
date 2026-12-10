package ec.edu.uce.skillcheck.core.attempt.application.port.out;

import java.io.InputStream;

/**
 * Output port for binary audio storage. Implementations must not log object keys or file names.
 */
public interface AudioStoragePort {

    void store(String key, InputStream content, long size);

    void delete(String key);
}
