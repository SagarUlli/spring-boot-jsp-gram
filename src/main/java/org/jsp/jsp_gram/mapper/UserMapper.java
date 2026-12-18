package org.jsp.jsp_gram.mapper;

import java.util.List;

import org.jsp.jsp_gram.dto.PostResponse;
import org.jsp.jsp_gram.dto.UserResponse;
import org.jsp.jsp_gram.dto.UserSummaryResponse;
import org.jsp.jsp_gram.model.User;

public class UserMapper {

    private UserMapper() {
    }

    /** The user's own view: includes contact details. */
    public static UserResponse toResponse(User user) {
        return toResponse(user, user);
    }

    /** Public fields only, without posts. For comments. */
    public static UserResponse toPublicCard(User user) {

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFirstname(user.getFirstname());
        response.setLastname(user.getLastname());
        response.setUsername(user.getUsername());
        response.setImageUrl(user.getImageUrl());
        response.setPrime(user.isPrime());
        return response;
    }

    /** A profile as seen by {@code viewer}. */
    public static UserResponse toResponse(User user, User viewer) {

        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setFirstname(user.getFirstname());
        response.setLastname(user.getLastname());
        response.setUsername(user.getUsername());

        // Contact details are private to the account owner
        if (viewer != null && viewer.getId() == user.getId()) {
            response.setEmail(user.getEmail());
            response.setMobile(user.getMobile());
            response.setGender(user.getGender());
        }

        response.setFollowing(viewer != null && viewer.getFollowing().contains(user));

        response.setBio(user.getBio());
        response.setImageUrl(user.getImageUrl());

        response.setPrime(user.isPrime());

        response.setFollowersCount(user.getFollowers().size());
        response.setFollowingCount(user.getFollowing().size());

        List<PostResponse> posts = user.getPosts()
                .stream()
                .map(post -> PostMapper.toResponse(post, viewer))
                .toList();

        response.setPosts(posts);
        response.setPostCount(posts.size());

        return response;
    }


    public static UserSummaryResponse toSummaryResponse(User user) {

        if (user == null) {
            return null;
        }

        return new UserSummaryResponse(
                user.getId(),
                user.getFirstname(),
                user.getLastname(),
                user.getUsername(),
                user.getImageUrl()
        );
    }
}