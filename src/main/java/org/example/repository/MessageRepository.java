package org.example.repository;

import org.example.entity.Message;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId ORDER BY m.createdAt ASC")
    Page<Message> findByChatId(@Param("chatId") Long chatId, Pageable pageable);

    @Query("SELECT m FROM Message m WHERE m.chat.id = :chatId ORDER BY m.createdAt ASC")
    Page<Message> findByChatIdAndNotDeleted(@Param("chatId") Long chatId, Pageable pageable);

    Page<Message> findByChatIdAndDeletedForUserFalse(Long chatId, Pageable p);
}
