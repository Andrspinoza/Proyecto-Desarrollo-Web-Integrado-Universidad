package com.utp.quesale.profiles.application.handlers.commands;

import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.application.dtos.ProfileVisitorsDto;
import com.utp.quesale.profiles.application.exceptions.StudentNotFoundException;
import com.utp.quesale.profiles.domain.aggregates.ProfileVisit;
import com.utp.quesale.profiles.domain.repositories.ProfileVisitRepository;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import com.utp.quesale.profiles.domain.events.ProfileViewedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
public class ProfileVisitHandler {
    public static final int HINTS = 6;
    private final ProfileVisitRepository visits;
    private final StudentRepository students;
    private final ModerationContextFacade moderation;
    private final SubscriptionsContextFacade subscriptions;
    private final Clock clock;
    private ApplicationEventPublisher publisher = event -> { };

    public ProfileVisitHandler(ProfileVisitRepository visits, StudentRepository students,
                               ModerationContextFacade moderation, SubscriptionsContextFacade subscriptions,
                               Clock clock) {
        this.visits = visits;
        this.students = students;
        this.moderation = moderation;
        this.subscriptions = subscriptions;
        this.clock = clock;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Transactional
    public void register(Long viewerId, Long viewedId) {
        if (viewerId.equals(viewedId)) return;
        if (!students.existsById(viewedId)) throw new StudentNotFoundException(viewedId);
        if (moderation.isBlocked(viewerId, viewedId)) return;
        ProfileVisit visit = visits.find(viewerId, viewedId).orElse(null);
        int before = visit == null ? 0 : visit.getTimes();
        if (visit == null) visit = ProfileVisit.first(viewerId, viewedId, clock.instant());
        else visit.viewedAgain(clock.instant());
        visits.save(visit);
        if (visit.getTimes() > before) publisher.publishEvent(new ProfileViewedEvent(viewerId, viewedId, clock.instant()));
    }

    @Transactional
    public ProfileVisitorsDto visitorsOf(Long studentId) {
        List<ProfileVisit> mine = visits.findByViewedId(studentId).stream()
                .filter(visit -> !moderation.isBlocked(studentId, visit.getViewerId()))
                .toList();
        int total = mine.stream().mapToInt(ProfileVisit::getTimes).sum();
        boolean locked = !subscriptions.seesWhoLikesYou(studentId);
        List<ProfileVisitorsDto.Visitor> visitors = locked ? List.of() : mine.stream()
                .limit(50)
                .map(visit -> new ProfileVisitorsDto.Visitor(visit.getViewerId(), visit.getTimes(), visit.getLastViewedAt()))
                .toList();
        List<ProfileVisitorsDto.Hint> hints = !locked ? List.of() : mine.stream()
                .sorted(java.util.Comparator.comparing(ProfileVisit::getLastViewedAt).reversed())
                .limit(HINTS)
                .map(visit -> hintOf(visit, studentId))
                .flatMap(java.util.Optional::stream)
                .toList();
        return new ProfileVisitorsDto(mine.size(), total, locked, visitors, hints);
    }

    private java.util.Optional<ProfileVisitorsDto.Hint> hintOf(ProfileVisit visit, Long viewedId) {
        Long myUniversity = students.findById(viewedId).map(com.utp.quesale.profiles.domain.aggregates.Student::getUniversityId).orElse(null);
        return students.findById(visit.getViewerId()).map(viewer -> new ProfileVisitorsDto.Hint(
                viewer.getFullName().firstName().substring(0, 1).toUpperCase(),
                viewer.getProfile() == null || viewer.getProfile().getGender() == null ? null : viewer.getProfile().getGender().name(),
                viewer.getUniversityId() != null && viewer.getUniversityId().equals(myUniversity),
                visit.getLastViewedAt()));
    }
}
