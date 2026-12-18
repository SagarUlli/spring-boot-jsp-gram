package org.jsp.jsp_gram.service;

import org.jsp.jsp_gram.repository.NotificationRepository;
import java.util.ArrayList;
import java.util.List;

import org.jsp.jsp_gram.dto.ApiResponse;
import org.jsp.jsp_gram.dto.PostRequest;
import org.jsp.jsp_gram.dto.PostResponse;
import org.jsp.jsp_gram.exception.AuthException;
import org.jsp.jsp_gram.helper.CloudinaryHelper;
import org.jsp.jsp_gram.mapper.PostMapper;
import org.jsp.jsp_gram.model.Post;
import org.jsp.jsp_gram.model.User;
import org.jsp.jsp_gram.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

	private final CloudinaryHelper cloudinaryHelper;

	private final PostRepository postRepository;

	private final CurrentUserService currentUserService;

	private final FeedCacheService feedCacheService;

	private final NotificationService notificationService;

	private final NotificationRepository notificationRepository;

	private Post getPostById(int id) {

		return postRepository.findById(id).orElseThrow(() -> new AuthException("Post not found"));

	}

	private void validatePostOwner(Post post, User user) {

		if (post.getUser().getId() != user.getId()) {

			throw new AuthException("Unauthorized");

		}

	}

	@Transactional
	public ApiResponse<PostResponse> createPostRest(PostRequest request) {

		User user = currentUserService.getLoggedInUser();

		Post post = new Post();

		post.setCaption(request.getCaption());

		post.setUser(user);

		if (request.getImage() != null && !request.getImage().isEmpty()) {

			post.setImageUrl(cloudinaryHelper.saveImage(request.getImage()));

		}

		post = postRepository.save(post);

		feedCacheService.evictAuthorAndFollowers(user);

		return new ApiResponse<>(true, "Post created successfully", PostMapper.toResponse(post, user));

	}

	@Transactional(readOnly = true)
	public ApiResponse<List<PostResponse>> getFeed() {

		// Cache hit: answered from Redis without touching the database at all.
		int userId = currentUserService.getCurrentUserId();

		List<PostResponse> cached = feedCacheService.get(userId).orElse(null);

		if (cached != null) {
			return new ApiResponse<>(true, "Posts fetched successfully", cached);
		}

		User user = currentUserService.getLoggedInUser();

		List<User> users = new ArrayList<>(user.getFollowing());

		users.add(user);

		List<Post> posts = postRepository.findByUserInOrderByPostedTimeDesc(users);

		List<PostResponse> response = posts.stream().map(post -> PostMapper.toResponse(post, user)).toList();

		feedCacheService.put(userId, response);

		return new ApiResponse<>(true, "Posts fetched successfully", response);

	}

	@Transactional(readOnly = true)
	public ApiResponse<PostResponse> getPost(int id) {

		User user = currentUserService.getLoggedInUser();

		Post post = getPostById(id);

		return new ApiResponse<>(true, "Post fetched successfully", PostMapper.toResponse(post, user));

	}

	@Transactional
	public ApiResponse<PostResponse> updatePost(int id, PostRequest request) {

		User user = currentUserService.getLoggedInUser();

		Post post = getPostById(id);

		validatePostOwner(post, user);

		post.setCaption(request.getCaption());

		if (request.getImage() != null && !request.getImage().isEmpty()) {

			post.setImageUrl(cloudinaryHelper.saveImage(request.getImage()));

		}

		postRepository.save(post);

		feedCacheService.evictAuthorAndFollowers(user);

		return new ApiResponse<>(true, "Post updated successfully", PostMapper.toResponse(post, user));

	}

	@Transactional
	public ApiResponse<Void> deletePost(int id) {

		User user = currentUserService.getLoggedInUser();

		Post post = getPostById(id);

		validatePostOwner(post, user);

		// Both tables hold foreign keys to the post
		notificationRepository.deleteByPost(post);
		postRepository.removeFromBookmarks(post.getId());
		postRepository.delete(post);

		feedCacheService.evictAuthorAndFollowers(user);

		return new ApiResponse<>(true, "Post deleted successfully");

	}

	// LIKE

	@Transactional
	public ApiResponse<PostResponse> likePost(int id) {

		User user = currentUserService.getLoggedInUser();

		Post post = getPostById(id);

		if (!post.hasLiked(user.getId())) {

			post.getLikedUsers().add(user);

			postRepository.save(post);

			notificationService.createLikeNotification(user, post);

		}

		feedCacheService.evict(user.getId());

		return new ApiResponse<>(true, "Post liked", PostMapper.toResponse(post, user));

	}

	// UNLIKE

	@Transactional
	public ApiResponse<PostResponse> unlikePost(int id) {

		User user = currentUserService.getLoggedInUser();

		Post post = getPostById(id);

		post.getLikedUsers().removeIf(u -> u.getId() == user.getId());

		postRepository.save(post);

		feedCacheService.evict(user.getId());

		return new ApiResponse<>(true, "Post unliked", PostMapper.toResponse(post, user));

	}

	// SHARE POST

	@Transactional
	public ApiResponse<PostResponse> sharePost(int id) {
		User currentUser = currentUserService.getLoggedInUser();

		// Atomic increment: concurrent shares are not lost
		if (postRepository.incrementShareCount(id) == 0) {
			throw new AuthException("Post not found");
		}

		Post post = getPostById(id);

		feedCacheService.evict(currentUser.getId());

		PostResponse response = PostMapper.toResponse(post, currentUser);

		return new ApiResponse<>(true, "Post shared successfully", response);
	}

}