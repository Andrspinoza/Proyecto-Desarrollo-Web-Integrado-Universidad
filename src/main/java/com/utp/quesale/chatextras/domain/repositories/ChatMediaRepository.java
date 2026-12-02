package com.utp.quesale.chatextras.domain.repositories;

import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;

import java.util.List;
import java.util.Optional;

public interface ChatMediaRepository {
    ChatMedia save(ChatMedia media);

    Optional<ChatMedia> findById(Long id);

    Optional<ChatMedia> findByIdForUpdate(Long id);

    List<ChatMedia> findBetween(Long studentId, Long otherStudentId, int limit);
}
