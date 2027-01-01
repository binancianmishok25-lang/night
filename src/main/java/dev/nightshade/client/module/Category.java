package dev.nightshade.client.module;

public enum Category {
    RENDER("Рендер"),
    PLAYER("Гравець"),
    WORLD("Світ"),
    CONFIG("Профілі");

    private final String title;
    Category(String title) { this.title = title; }
    public String title() { return title; }
}
