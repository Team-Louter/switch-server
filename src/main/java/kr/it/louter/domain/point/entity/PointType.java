package kr.it.louter.domain.point.entity;

public enum PointType {
    SIGN_UP(500),
    POST_CREATED(100),
    COMMENT_CREATED(50),
    POST_LIKED(10),
    STUDY_CREATED(30),
    MENTORING_QUESTION_CREATED(300),
    MENTORING_MESSAGE_CREATED(100),
    TYPING_COMPLETED(100),
    GITHUB_REGISTERED(100),
    LINKEDIN_REGISTERED(150);

    private final int amount;

    PointType(int amount) {
        this.amount = amount;
    }

    public int getAmount() {
        return amount;
    }
}
