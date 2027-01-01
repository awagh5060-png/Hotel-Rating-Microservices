package com.microservices.mivroservices.services;

import com.microservices.mivroservices.dto.PageResponse;
import com.microservices.mivroservices.dto.UserRequest;
import com.microservices.mivroservices.dto.UserResponse;

public interface UserServices {

    UserResponse saveUser(UserRequest request);

    PageResponse<UserResponse> getAllUsers(int page, int size);

    UserResponse getUser(Long id);

    UserResponse updateUser(Long id, UserRequest request);

    void deleteUser(Long id);
}
