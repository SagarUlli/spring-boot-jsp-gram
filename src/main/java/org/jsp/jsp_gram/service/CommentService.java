package org.jsp.jsp_gram.service;

import java.util.List;

import org.jsp.jsp_gram.dto.ApiResponse;
import org.jsp.jsp_gram.dto.CommentRequest;
import org.jsp.jsp_gram.dto.CommentResponse;
import org.jsp.jsp_gram.exception.AuthException;
import org.jsp.jsp_gram.mapper.CommentMapper;
import org.jsp.jsp_gram.model.Comment;
import org.jsp.jsp_gram.model.Post;
import org.jsp.jsp_gram.model.User;
import org.jsp.jsp_gram.repository.CommentRepository;
import org.jsp.jsp_gram.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentService {

	private final CommentRepository commentRepository;

	private final PostRepository postRepository;

	private final CurrentUserService currentUserService;

	private final FeedCacheService feedCacheService;

	private final NotificationService notificationService;

	private Post getPostById(int id) {

		return postRepository.findById(id).orElseThrow(() -> new AuthException("Post not found"));

	}

	private Comment getCommentById(int id) {

		return commentRepository.findById(id).orElseThrow(() -> new AuthException("Comment not found"));

	}

	// ADD COMMENT

	@Transactional
	public ApiResponse<CommentResponse> addComment(

			int postId,

			CommentRequest request

	) {

		User user = currentUserService.getLoggedInUser();

		Post post = getPostById(postId);

		Comment comment = new Comment();

		comment.setComment(request.getComment());

		comment.setUser(user);

		comment.setPost(post);

		commentRepository.save(comment);

		notificationService.createCommentNotification(user, post);

		feedCacheService.evict(user.getId());

		return new ApiResponse<>(

				true,

				"Comment added successfully",

				CommentMapper.toResponse(comment)

		);

	}

	// GET COMMENTS

	@Transactional(readOnly = true)
	public ApiResponse<List<CommentResponse>> getComments(

			int postId

	) {

		currentUserService.getLoggedInUser();

		Post post = getPostById(postId);

		List<CommentResponse> comments =

				post.getComments().stream()

						.sorted((c1, c2) -> c2.getCommentedTime().compareTo(c1.getCommentedTime()))

						.map(CommentMapper::toResponse)

						.toList();

		return new ApiResponse<>(

				true,

				"Comments fetched successfully",

				comments

		);

	}

	// DELETE COMMENT

	@Transactional
	public ApiResponse<Void> deleteComment(

			int commentId

	) {

		User user = currentUserService.getLoggedInUser();

		Comment comment = getCommentById(commentId);

		if (comment.getUser().getId() != user.getId()) {

			throw new AuthException("Unauthorized");

		}

		commentRepository.delete(comment);

		feedCacheService.evict(user.getId());

		return new ApiResponse<>(

				true,

				"Comment deleted successfully"

		);

	}

}