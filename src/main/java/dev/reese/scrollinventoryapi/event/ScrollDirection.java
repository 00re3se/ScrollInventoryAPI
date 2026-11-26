package dev.reese.scrollinventoryapi.event;

public enum ScrollDirection {
    PREVIOUS,
    NEXT;

    public static ScrollDirection fromStep(int step) {
        return step > 0 ? NEXT : PREVIOUS;
    }
}
