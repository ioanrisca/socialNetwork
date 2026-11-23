package repository;

import domain.Friendship;
import domain.User;
import util.Page;
import util.Pageable;

public interface FriendshipRepository extends PagingRepository<Integer, Friendship>{

    Page<User> findFriendsOnPage(Integer id, Pageable pageable);
}
