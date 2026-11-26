package id.mangkal.conversation;

import org.springframework.stereotype.Component;

@Component
record Replies(PlanReplies plans, ReportReplies reports, VisitReplies visits) {}
