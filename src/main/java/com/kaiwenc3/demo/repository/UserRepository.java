package com.kaiwenc3.demo.repository;

import com.kaiwenc3.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
