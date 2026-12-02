package com.utp.quesale.chatextras.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.chatextras.infrastructure.persistence.jpa.entities.ChatMediaJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatMediaJpaRepository extends JpaRepository<ChatMediaJpaEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from ChatMediaJpaEntity m where m.id = :id")
    Optional<ChatMediaJpaEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("select m from ChatMediaJpaEntity m where (m.sender.id = :a and m.recipient.id = :b) or (m.sender.id = :b and m.recipient.id = :a) order by m.createdAt desc, m.id desc")
    List<ChatMediaJpaEntity> findBetween(@Param("a") Long a, @Param("b") Long b, Pageable pageable);
}
