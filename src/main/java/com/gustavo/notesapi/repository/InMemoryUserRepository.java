package com.gustavo.notesapi.repository;

import com.gustavo.notesapi.model.UserAccount;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryUserRepository implements UserRepository {


    private final Map<String, UserAccount> byUsername = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(0);


    @Override
    public UserAccount save(UserAccount user) {
        if (user.getId() == null) {
            user.setId(idGen.incrementAndGet());
        }
        byUsername.put(user.getUsername(), user);
        return user;
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return Optional.ofNullable(byUsername.get(username));
    }

    @Override
    public boolean existsByUsername(String username) {
        return byUsername.containsKey(username);
    }
}
