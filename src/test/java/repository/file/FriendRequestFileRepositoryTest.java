package repository.file;

import domain.FriendRequest;
import domain.FriendRequestId;
import domain.RequestStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FriendRequestFileRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void missingFileStartsEmptyAndIsCreatedOnFirstSave() {
        Path requestFile = tempDir.resolve("nested").resolve("requests.txt");
        FriendRequestFileRepository repository = new FriendRequestFileRepository(requestFile.toString());

        assertFalse(repository.findAll().iterator().hasNext());
        repository.save(new FriendRequest(1, 2));

        assertTrue(Files.exists(requestFile));
        FriendRequest stored = repository.findOne(new FriendRequestId(1, 2));
        assertEquals(RequestStatus.PENDING, stored.getStatus());
    }

    @Test
    void rejectedRequestCanBeResetAndPersistedForResending() {
        Path requestFile = tempDir.resolve("requests.txt");
        FriendRequestFileRepository repository = new FriendRequestFileRepository(requestFile.toString());
        FriendRequest rejected = new FriendRequest(
                1, 2, LocalDateTime.parse("2020-01-01T00:00:00"), RequestStatus.REJECTED);
        repository.save(rejected);

        rejected.resetForResend();
        repository.update(rejected);

        FriendRequest persisted = new FriendRequestFileRepository(requestFile.toString())
                .findOne(new FriendRequestId(1, 2));
        assertEquals(RequestStatus.PENDING, persisted.getStatus());
        assertTrue(persisted.getCreatedAt().isAfter(LocalDateTime.parse("2020-01-01T00:00:00")));
    }
}
