package org.jsp.jsp_gram;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;

import org.jsp.jsp_gram.model.Comment;
import org.jsp.jsp_gram.model.Post;
import org.jsp.jsp_gram.model.User;
import org.junit.jupiter.api.Test;

class EntityIdentityTest {

	@Test
	void differentUsersAreNotEqual() {
		User first = new User();
		first.setId(1);
		User second = new User();
		second.setId(2);

		assertEquals(2, new HashSet<>(Set.of(first, second)).size());
	}

	@Test
	void postWithCommentsCanBeHashed() {
		Post post = new Post();
		Comment comment = new Comment();
		comment.setPost(post);
		post.getComments().add(comment);

		assertDoesNotThrow(post::hashCode);
	}
}
