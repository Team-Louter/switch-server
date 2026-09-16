package kr.it.louter.domain.point.entity;

public enum PointType {
    SIGN_UP(500, "회원 가입", "보상"),
    POST_CREATED(100, "게시글 작성", "보상"),
    COMMENT_CREATED(50, "댓글 작성", "보상"),
    POST_LIKED(10, "좋아요", "보상"),
    STUDY_CREATED(30, "학습일지 작성", "보상"),
    MENTORING_QUESTION_CREATED(300, "멘토링 질문 작성", "보상"),
    MENTORING_MESSAGE_CREATED(100, "멘토링 답변 작성", "보상"),
    TYPING_COMPLETED(100, "타자연습", "보상"),
    GITHUB_REGISTERED(100, "GitHub 등록", "보상"),
    LINKEDIN_REGISTERED(150, "LinkedIn 등록", "보상"),
    ITEM_PURCHASE(0, null, "효과 구매");

    private final int amount;
    private final String displayName;
    private final String category;

    PointType(int amount, String displayName, String category) {
        this.amount = amount;
        this.displayName = displayName;
        this.category = category;
    }

    public int getAmount() {
        return amount;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCategory() {
        return category;
    }
}
