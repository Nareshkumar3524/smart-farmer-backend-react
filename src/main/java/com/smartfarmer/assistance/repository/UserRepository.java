package com.smartfarmer.assistance.repository;

import com.smartfarmer.assistance.domain.User;
import com.smartfarmer.assistance.domain.User.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

    boolean existsByMobileAndRole(String mobile, UserRole role);
}
