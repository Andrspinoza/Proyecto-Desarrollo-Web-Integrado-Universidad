package com.utp.quesale.confessions.application.handlers.commands;

import com.utp.quesale.confessions.application.commands.PublishConfessionCommand;
import com.utp.quesale.confessions.application.commands.RemoveConfessionCommand;
import com.utp.quesale.confessions.application.commands.ReplyCommand;
import com.utp.quesale.confessions.application.commands.ReportContentCommand;
import com.utp.quesale.confessions.application.services.ConfessionAccess;
import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;
import com.utp.quesale.confessions.domain.aggregates.ContentReport;
import com.utp.quesale.confessions.domain.exceptions.AlreadyReportedException;
import com.utp.quesale.confessions.domain.exceptions.ConfessionNotFoundException;
import com.utp.quesale.confessions.domain.exceptions.DailyLimitReachedException;
import com.utp.quesale.confessions.domain.exceptions.ReplyNotFoundException;
import com.utp.quesale.confessions.domain.repositories.ConfessionRepository;
import com.utp.quesale.confessions.domain.repositories.ContentReportRepository;
import com.utp.quesale.confessions.domain.repositories.ReplyRepository;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import com.utp.quesale.confessions.domain.events.ConfessionRepliedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class ConfessionCommandHandler {
    public static final int DAILY_LIMIT = 3;
    public static final int REPORTS_TO_HIDE = 2;

    private final ConfessionRepository confessions;
    private final ReplyRepository replies;
    private final ContentReportRepository reports;
    private final ProfilesContextFacade profiles;
    private final ConfessionAccess access;
    private final FeatureFlags features;
    private final Clock clock;
    private final ApplicationEventPublisher publisher;

    public ConfessionCommandHandler(ConfessionRepository confessions, ReplyRepository replies, ContentReportRepository reports,
                                    ProfilesContextFacade profiles, ConfessionAccess access, FeatureFlags features, Clock clock,
                                    ApplicationEventPublisher publisher) {
        this.publisher = publisher;
        this.confessions = confessions;
        this.replies = replies;
        this.reports = reports;
        this.profiles = profiles;
        this.access = access;
        this.features = features;
        this.clock = clock;
    }

    @Transactional
    public Long publish(PublishConfessionCommand command) {
        features.require(Feature.CONFESSIONS);
        Long universityId = profiles.universityOfStudent(command.authorId())
                .orElseThrow(() -> new ConfessionNotFoundException(command.authorId()));
        Instant now = clock.instant();
        if (confessions.countByAuthorSince(command.authorId(), now.minus(Duration.ofHours(24))) >= DAILY_LIMIT)
            throw new DailyLimitReachedException(DAILY_LIMIT);
        return confessions.save(Confession.publish(universityId, command.authorId(), command.text(), now)).getId();
    }

    @Transactional
    public void remove(RemoveConfessionCommand command) {
        features.require(Feature.CONFESSIONS);
        Confession confession = confessions.findById(command.confessionId())
                .orElseThrow(() -> new ConfessionNotFoundException(command.confessionId()));
        confession.remove(command.requesterId());
        confessions.save(confession);
    }

    @Transactional
    public Long reply(ReplyCommand command) {
        Confession confession = access.visibleTo(command.confessionId(), command.authorId());
        ConfessionReply reply = ConfessionReply.write(confession, command.authorId(), command.text(), command.reveal(), clock.instant());
        Long id = replies.save(reply).getId();
        if (!confession.isWrittenBy(command.authorId()))
            publisher.publishEvent(new ConfessionRepliedEvent(confession.getId(), confession.getAuthorId(), command.authorId(), clock.instant()));
        return id;
    }

    @Transactional
    public void report(ReportContentCommand command) {
        Long confessionId = command.targetId();
        ConfessionReply reply = null;
        if (command.target() == ReportTarget.REPLY) {
            reply = replies.findById(command.targetId()).orElseThrow(() -> new ReplyNotFoundException(command.targetId()));
            confessionId = reply.getConfessionId();
        }
        Confession confession = access.visibleTo(confessionId, command.reporterId());
        boolean own = reply == null ? confession.isWrittenBy(command.reporterId()) : reply.isWrittenBy(command.reporterId());
        if (own) throw new IllegalArgumentException("You cannot report your own content");
        if (reports.exists(command.target(), command.targetId(), command.reporterId())) throw new AlreadyReportedException();
        reports.save(new ContentReport(null, command.target(), command.targetId(), command.reporterId(), command.reason(), clock.instant()));
        if (reports.count(command.target(), command.targetId()) < REPORTS_TO_HIDE) return;
        if (reply == null) {
            confession.hide();
            confessions.save(confession);
        } else {
            reply.hide();
            replies.save(reply);
        }
    }
}
