package service;

import domain.FriendRequest;
import domain.FriendRequestId;
import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import org.junit.jupiter.api.Test;
import repository.InMemoryRepository;
import repository.Repository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class FriendRequestServiceTest {
    @Test
    void acceptedRequestRemainsPersistedAfterFriendshipIsCreated() {
        TestContext context = new TestContext();
        FriendRequest request = context.service.sendRequest(context.sender.getId(), context.receiver.getId());

        context.service.respondToRequest(
                request.getId(), context.receiver.getId(), FriendRequest.Status.ACCEPTED);

        FriendRequest persisted = context.requestRepository.findOne(request.getId());
        assertNotNull(persisted);
        assertEquals(FriendRequest.Status.ACCEPTED, persisted.getStatus());
        assertNotNull(context.friendshipRepository.findOne(
                new FriendshipId(context.sender.getId(), context.receiver.getId())));

        FriendRequestService restartedService = context.createService();
        List<FriendRequest> requests = restartedService.getAllRequests();
        assertEquals(1, requests.size());
        assertEquals(FriendRequest.Status.ACCEPTED, requests.get(0).getStatus());
    }

    @Test
    void rejectedRequestRemainsPersisted() {
        TestContext context = new TestContext();
        FriendRequest request = context.service.sendRequest(context.sender.getId(), context.receiver.getId());

        context.service.respondToRequest(
                request.getId(), context.receiver.getId(), FriendRequest.Status.REJECTED);

        FriendRequest persisted = context.requestRepository.findOne(request.getId());
        assertNotNull(persisted);
        assertEquals(FriendRequest.Status.REJECTED, persisted.getStatus());
    }

    private static class TestContext {
        private final Repository<Integer, User> userRepository =
                new InMemoryRepository<>(new UserValidator());
        private final Repository<FriendshipId, Friendship> friendshipRepository =
                new InMemoryRepository<>(new FriendshipValidator());
        private final Repository<FriendRequestId, FriendRequest> requestRepository =
                new InMemoryRepository<>(request -> { });
        private final User sender = saveUser("sender");
        private final User receiver = saveUser("receiver");
        private final FriendshipService friendshipService =
                new FriendshipService(userRepository, friendshipRepository, 10);
        private final FriendRequestService service = createService();

        private User saveUser(String username) {
            User user = new User(username, "First", "Last");
            userRepository.save(user);
            return user;
        }

        private FriendRequestService createService() {
            return new FriendRequestService(
                    userRepository, friendshipRepository, friendshipService, requestRepository);
        }
    }
}
