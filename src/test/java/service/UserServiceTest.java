package service;

import domain.Friendship;
import domain.FriendshipId;
import domain.User;
import org.junit.jupiter.api.Test;
import repository.InMemoryRepository;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserServiceTest {

    @Test
    void largestGroupReturnsLargestConnectedComponent() {
        InMemoryRepository<Integer, User> users = new InMemoryRepository<>(user -> { });
        InMemoryRepository<FriendshipId, Friendship> friendships = new InMemoryRepository<>(friendship -> { });
        for (int id = 1; id <= 7; id++) {
            User user = new User("user" + id, "First", "Last");
            user.setId(id);
            users.save(user);
        }

        friendships.save(new Friendship(1, 2));
        friendships.save(new Friendship(2, 3));
        friendships.save(new Friendship(4, 5));
        friendships.save(new Friendship(4, 6));
        friendships.save(new Friendship(4, 7));

        UserService service = new UserService(users, friendships, 3);

        assertEquals(Set.of(4, 5, 6, 7), Set.copyOf(service.getLargestGroup()));
    }
}
