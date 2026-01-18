package kr.it.louter.domain.post.entity;

public enum PostTag {
    // INFORMATION
    INFO_BACKEND(PostCategory.INFORMATION),
    INFO_FRONTEND(PostCategory.INFORMATION),
    INFO_DESIGN(PostCategory.INFORMATION),
    INFO_AI(PostCategory.INFORMATION),
    INFO_ETC(PostCategory.INFORMATION),
    INFO_SCHOOL(PostCategory.INFORMATION),

    // ROADMAP
    ROADMAP_BACKEND(PostCategory.ROADMAP),
    ROADMAP_FRONTEND(PostCategory.ROADMAP),
    ROADMAP_ETC(PostCategory.ROADMAP),

    // CONTEST
    HACKATHON(PostCategory.CONTEST),
    IDEA_CONTEST(PostCategory.CONTEST),
    ALGORITHM(PostCategory.CONTEST),
    AI_DATA(PostCategory.CONTEST),
    YOUTH_CONTEST(PostCategory.CONTEST),
    CONTEST_ETC(PostCategory.CONTEST),
    RECRUITMENT(PostCategory.CONTEST),

    // QNA
    Q_BACKEND(PostCategory.QNA),
    Q_FRONTEND(PostCategory.QNA),
    Q_DESIGN(PostCategory.QNA),
    Q_PLANNING(PostCategory.QNA),
    Q_ETC(PostCategory.QNA);

    private final PostCategory category;

    PostTag(PostCategory category) {
        this.category = category;
    }

    public boolean isValidCategory(PostCategory category) {
        return this.category == category;
    }
}
