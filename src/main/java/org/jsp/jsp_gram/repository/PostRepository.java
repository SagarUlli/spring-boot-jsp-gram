package org.jsp.jsp_gram.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import java.util.List;

import org.jsp.jsp_gram.model.Post;
import org.jsp.jsp_gram.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Integer> {
	List<Post> findByUser(User user);

	List<Post> findByUserIn(List<User> users);

	List<Post> findByUserInOrderByPostedTimeDesc(List<User> users);

	@Modifying
	@Query("update Post p set p.shareCount = p.shareCount + 1 where p.id = :id")
	int incrementShareCount(@Param("id") int id);

	@Modifying
	@Query(value = "delete from user_bookmarks where post_id = :id", nativeQuery = true)
	void removeFromBookmarks(@Param("id") int id);
}
