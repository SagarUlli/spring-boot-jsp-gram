package org.jsp.jsp_gram.service;

import org.jsp.jsp_gram.dto.ApiResponse;
import org.jsp.jsp_gram.dto.ProfileRequest;
import org.jsp.jsp_gram.dto.UserResponse;
import org.jsp.jsp_gram.exception.AuthException;
import org.jsp.jsp_gram.helper.CloudinaryHelper;
import org.jsp.jsp_gram.mapper.UserMapper;
import org.jsp.jsp_gram.model.User;
import org.jsp.jsp_gram.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {

	private final UserRepository userRepository;
	private final CurrentUserService currentUserService;
	private final CloudinaryHelper cloudinaryHelper;
	private final FeedCacheService feedCacheService;

	/**
	 * Get logged-in user's profile.
	 */
	@Transactional(readOnly = true)
	public ApiResponse<UserResponse> getMyProfile() {

		User user = currentUserService.getLoggedInUser();

		return new ApiResponse<>(true, "Profile fetched successfully", UserMapper.toResponse(user));
	}

	/**
	 * Get another user's profile.
	 */
	@Transactional(readOnly = true)
	public ApiResponse<UserResponse> getProfile(int id) {

		User viewer = currentUserService.getLoggedInUser();

		User user = userRepository.findById(id).orElseThrow(() -> new AuthException("User not found"));

		return new ApiResponse<>(true, "Profile fetched successfully", UserMapper.toResponse(user, viewer));
	}

	/**
	 * Update profile.
	 */

	@Transactional
	public ApiResponse<UserResponse> updateProfile(ProfileRequest request) {

		User user = currentUserService.getLoggedInUser();

		if (request.getFirstname() != null) {
			user.setFirstname(request.getFirstname());
		}
		if (request.getLastname() != null) {
			user.setLastname(request.getLastname());
		}
		if (request.getBio() != null) {
			user.setBio(request.getBio());
		}

		if (request.getImage() != null && !request.getImage().isEmpty()) {
			user.setImageUrl(cloudinaryHelper.saveImage(request.getImage()));
		}

		user = userRepository.save(user);

		// Name/photo appear on this user's posts in their followers' feeds.
		feedCacheService.evictAuthorAndFollowers(user);

		return new ApiResponse<>(true, "Profile updated successfully", UserMapper.toResponse(user));
	}
}