package com.credit.risk.repository;

import com.credit.risk.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findBySsn(String ssn);

    Optional<User> findByEmail(String email);
}
