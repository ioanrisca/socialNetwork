package service;

import domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import repository.Repository;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link FriendRequestService} using JUnit 5 and Mockito.
 */
@ExtendWith(MockitoExtension.class)
class FriendRequestServiceTest {

    @Mock
    private Repository<FriendRequestId, FriendRequest> requestRepository;

    @Mock
    private Repository<Integer, User> userRepository;

    @Mock
    private Repository<FriendshipId, Friendship> friendshipRepository;

    @Mock
    private FriendshipService friendshipService;

    private FriendRequestService service;

    @BeforeEach
    void setUp() {
        service = new FriendRequestService(
                userRepository,
                friendshipRepository,
                friendshipService,
                requestRepository
        );
    }

    @Test
    void sendRequest_toSelf_throwsException() {
        assertThrows(ServiceException.class, () -> service.sendRequest(1, 1));
        verify(requestRepository, never()).save(any());
    }

    @Test
    void sendRequest_duplicatePendingRequest_throwsException() {
        User u1 = new User("ana", "Ana", "Pop");
        u1.setId(1);
        User u2 = new User("ion", "Ion", "Ionescu");
        u2.setId(2);

        FriendRequest existingPending = new FriendRequest(1, 2);
        existingPending.setStatus(RequestStatus.PENDING);

        when(userRepository.findOne(1)).thenReturn(u1);
        when(userRepository.findOne(2)).thenReturn(u2);
        when(requestRepository.findOne(new FriendRequestId(1, 2))).thenReturn(existingPending);

        assertThrows(ServiceException.class, () -> service.sendRequest(1, 2));
        verify(requestRepository, never()).save(any());
    }

    @Test
    void respondToRequest_approve_updatesStatusAndSavesFriendship() {
        FriendRequest pending = new FriendRequest(1, 2);
        pending.setId(new FriendRequestId(1, 2));
        pending.setStatus(RequestStatus.PENDING);

        when(requestRepository.findOne(new FriendRequestId(1, 2))).thenReturn(pending);

        service.respondToRequest(new FriendRequestId(1, 2), 2, RequestStatus.APPROVED);

        assertEquals(RequestStatus.APPROVED, pending.getStatus());
        verify(requestRepository).update(pending);
        verify(friendshipService).addFriendshipByIds(1, 2);
    }

    @Test
    void respondToRequest_reject_updatesStatusAndDoesNotSaveFriendship() {
        FriendRequest pending = new FriendRequest(1, 2);
        pending.setId(new FriendRequestId(1, 2));
        pending.setStatus(RequestStatus.PENDING);

        when(requestRepository.findOne(new FriendRequestId(1, 2))).thenReturn(pending);

        service.respondToRequest(new FriendRequestId(1, 2), 2, RequestStatus.REJECTED);

        assertEquals(RequestStatus.REJECTED, pending.getStatus());
        verify(requestRepository).update(pending);
        verify(friendshipService, never()).addFriendshipByIds(any(), any());
    }

    @Test
    void sendRequest_afterRejection_resetsExistingRequest() {
        FriendRequest rejected = new FriendRequest(
                1, 2, LocalDateTime.parse("2020-01-01T00:00:00"), RequestStatus.REJECTED);
        FriendRequestId requestId = new FriendRequestId(1, 2);

        when(userRepository.findOne(1)).thenReturn(new User("ana", "Ana", "Pop"));
        when(userRepository.findOne(2)).thenReturn(new User("ion", "Ion", "Ionescu"));
        when(friendshipRepository.findOne(new FriendshipId(1, 2))).thenReturn(null);
        when(requestRepository.findOne(requestId)).thenReturn(rejected);

        FriendRequest resent = service.sendRequest(1, 2);

        assertEquals(rejected, resent);
        assertEquals(RequestStatus.PENDING, resent.getStatus());
        assertTrue(resent.getCreatedAt().isAfter(LocalDateTime.parse("2020-01-01T00:00:00")));
        verify(requestRepository).update(rejected);
        verify(requestRepository, never()).save(any());
    }
}