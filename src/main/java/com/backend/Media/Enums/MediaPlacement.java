package com.backend.Media.Enums;


public enum MediaPlacement {
    LOGO(MediaType.IMAGE, 1),
    FAVICON(MediaType.IMAGE, 1),
    BANNER(MediaType.IMAGE, 4),
    ABOUT_BANNER(MediaType.IMAGE, 1),
    REEL(MediaType.VIDEO, 5),
    ABOUT_REEL(MediaType.VIDEO, 1);

    private final MediaType type;
    private final int maxSlots;

    MediaPlacement(MediaType type, int maxSlots) {
        this.type = type;
        this.maxSlots = maxSlots;
    }

    public MediaType getType() { return type; }
    public int getMaxSlots() { return maxSlots; }

    public static MediaPlacement from(String value) {
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid placement: " + value);
        }
    }
}
