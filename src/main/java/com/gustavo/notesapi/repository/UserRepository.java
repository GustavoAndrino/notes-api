package com.gustavo.notesapi.repository;

import com.gustavo.notesapi.model.UserAccount;

import java.util.Optional;

public interface UserRepository {

    UserAccount save(UserAccount user);

    Optional<UserAccount> findByUsername(String username);

    boolean existsByUsername (String username);
}
