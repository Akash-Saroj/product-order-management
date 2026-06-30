package com.tts.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.tts.entity.User;
import org.springframework.stereotype.Repository;



@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
}

