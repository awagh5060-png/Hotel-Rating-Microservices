package com.microservices.mivroservices.services;

import com.microservices.mivroservices.dto.*;
import com.microservices.mivroservices.entity.User;
import com.microservices.mivroservices.exception.ResourceNotFoundException;
import com.microservices.mivroservices.external.RemoteLookups;
import com.microservices.mivroservices.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class UserServicesImpl implements UserServices {

    private final UserRepository userRepository;
    private final RemoteLookups remote;

    public UserServicesImpl(UserRepository userRepository, RemoteLookups remote) {
        this.userRepository = userRepository;
        this.remote = remote;
    }

    @Override
    public UserResponse saveUser(UserRequest request) {
        return UserResponse.from(userRepository.save(apply(new User(), request)));
    }

    @Override
    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        return PageResponse.of(userRepository.findAll(PageRequest.of(page, size, Sort.by("id"))), UserResponse::from);
    }

    @Override
    public UserResponse getUser(Long id) {
        User user = find(id);

        Optional<List<RatingView>> ratings = remote.ratingsOf(id);
        if (ratings.isEmpty()) {
            return UserResponse.from(user, List.of(), false);
        }

        Map<Long, HotelView> hotels = remote.hotelsById(ratings.get().stream().map(RatingView::hotelId).toList());
        List<RatingView> detailed = ratings.get().stream()
                .map(r -> r.hotelId() == null ? r : r.withHotel(hotels.get(r.hotelId())))
                .toList();
        return UserResponse.from(user, detailed, true);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        return UserResponse.from(apply(find(id), request));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        userRepository.delete(find(id));
    }

    private User find(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    private static User apply(User user, UserRequest request) {
        user.setName(request.user_name());
        user.setEmail(request.user_email());
        return user;
    }
}
