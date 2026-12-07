package com.test.webServerApp.repository;

import com.test.webServerApp.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {

    Optional<Message> findFirstByOrderByIdDesc();

}
