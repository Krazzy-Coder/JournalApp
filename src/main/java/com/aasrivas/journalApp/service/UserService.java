package com.aasrivas.journalApp.service;

import com.aasrivas.journalApp.entity.User;
import com.aasrivas.journalApp.repository.UserRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

@Component
public class UserService {
    @Autowired
    private UserRepository userRepository;

    private final ReentrantLock lock = new ReentrantLock();

    @Transactional
    public void createUser(User user) {
        lock.lock();
        try {
            user.setRoles(Arrays.asList("USER"));
            user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
            userRepository.save(user);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public void createAdmin(User user) {
        lock.lock();
        try {
            user.setRoles(Arrays.asList("USER", "ADMIN"));
            user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
            userRepository.save(user);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public void saveUser(User user) {
        lock.lock();
        try {
            userRepository.save(user);
        } finally {
            lock.unlock();
        }
    }

    public Optional<User> getById(ObjectId id) {
        return userRepository.findById(id);
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    @Transactional
    public void update(Map<String, String> updates, String userName) {
        lock.lock();
        try {
            User existingUser = findByUserName(userName);
            updates.forEach((key, value) -> {
                switch (key) {
                    case "userName":
                        existingUser.setUserName(value);
                        break;
                    case "password":
                        existingUser.setPassword(new BCryptPasswordEncoder().encode(value));
                        break;
                }
            });

            userRepository.save(existingUser);
        } finally {
            lock.unlock();
        }
    }

    @Transactional
    public void delete(String userName) {
        lock.lock();
        try {
            User existingUser = findByUserName(userName);
            userRepository.deleteById(existingUser.getId());
        } finally {
            lock.unlock();
        }
    }

    public User findByUserName(String userName) {
        return userRepository.findByUserName(userName);
    }

}
