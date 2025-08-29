package com.aasrivas.journalApp.repository;

import com.aasrivas.journalApp.entity.User;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Lock;
import org.springframework.data.mongodb.repository.MongoRepository;

import javax.persistence.LockModeType;

public interface UserRepository extends MongoRepository<User, ObjectId> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    User findByUserName(String userName);
}


