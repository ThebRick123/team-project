package entity;

import java.time.LocalDateTime;
import java.util.Objects;


public class InternshipProfile {
    private final JobPosting job;
    private boolean applied;
    private String attachmentId;
    private LocalDateTime deadline;

    private InternshipProfile(InternshipProfileBuilder b) {
        applied = b.applied;
        job = b.job;
        this.attachmentId = b.attachmentId;
        deadline = b.deadline;
    }

    public boolean isApplied() {
        return applied;
    }

    public JobPosting getJob() {
        return job;
    }


    public String getAttachmentId() {
        return attachmentId;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void setApplied(boolean applied) {
        this.applied = applied;
    }

    public void setAttachmentId(String attachmentId) {
        this.attachmentId = attachmentId;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public static final class InternshipProfileBuilder {
        private final JobPosting job;
        private boolean applied = false;
        private String attachmentId;
        private LocalDateTime deadline;

        public InternshipProfileBuilder(JobPosting job) {
            this.job = Objects.requireNonNull(job);
        }

        public InternshipProfileBuilder applied(boolean applied){
            this.applied = applied;
            return this;
        }

        public InternshipProfileBuilder attachmentId(String attachmentId) {
            this.attachmentId = attachmentId;
            return this;
        }

        public InternshipProfileBuilder deadline(LocalDateTime deadline) {
            this.deadline = deadline;
            return this;
        }

        public InternshipProfile build() {
            return new InternshipProfile(this);
        }
    }
}


