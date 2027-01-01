package com.microservices.mivroservices.dto;

import com.microservices.mivroservices.entity.User;

import java.util.List;

/** ratingsAvailable is false when the rating service could not be reached. */
public record UserResponse(Long user_id, String user_name, String user_email,
                           List<RatingView> rating, boolean ratingsAvailable) {

    public static UserResponse from(User user) {
        return from(user, List.of(), true);
    }

    public static UserResponse from(User user, List<RatingView> ratings, boolean ratingsAvailable) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), ratings, ratingsAvailable);
    }
}
