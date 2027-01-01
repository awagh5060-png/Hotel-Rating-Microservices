package com.microservices.mivroservices.repository;

import com.microservices.mivroservices.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
