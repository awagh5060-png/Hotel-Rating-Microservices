package com.microservices.mivroservices.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.microservices.mivroservices.entity.User;

import java.util.List;

/**
 * rating and ratingsAvailable are only present on GET /user/{id}, the one call that looks ratings up.
 * ratingsAvailable is false when the rating service could not be reached.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(Long user_id, String user_name, String user_email,
                           List<RatingView> rating, Boolean ratingsAvailable) {

    public static UserResponse from(User user) {
        return from(user, null, null);
    }

    public static UserResponse from(User user, List<RatingView> ratings, Boolean ratingsAvailable) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), ratings, ratingsAvailable);
    }
}
