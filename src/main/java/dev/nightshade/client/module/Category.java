package dev.nightshade.client.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), RENDER("Render"), PLAYER("Player"), WORLD("World"), MISC("Misc"), CONFIG("Config");
    private final String title;
    Category(String title) { this.title = title; }
    public String title() { return title; }
}
