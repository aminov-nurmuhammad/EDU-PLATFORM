package org.example.repository;

import org.example.entity.ChatParticipant;
import org.example.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatParticipantRepository extends JpaRepository<ChatParticipant, Long> {
    List<ChatParticipant> findByUserId(Long userId);

    @Query("SELECT p FROM ChatParticipant p WHERE p.chat.id = :chatId AND p.user.id = :userId")
    Optional<ChatParticipant> findByChatIdAndUserId(@Param("chatId") Long chatId, @Param("userId") Long userId);

    Page<ChatParticipant> findByChatIdAndDeletedForUserFalse(Long chatId, Pageable p);
}
