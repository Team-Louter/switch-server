package kr.it.louter.domain.post.entity;

public enum PostCategory {
    NOTICE(false),
    FREE(false),
    ASSIGNMENT(false),
    INFORMATION(true),
    ROADMAP(true),
    CONTEST(true),
    QNA(true);

    private final boolean allowTag;

    PostCategory(boolean allowTag) {
        this.allowTag = allowTag;
    }

    public boolean allowTag() {
        return allowTag;
    }
}
