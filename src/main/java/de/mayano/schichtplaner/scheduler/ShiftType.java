package de.mayano.schichtplaner.scheduler;

public enum ShiftType {EARLY(8),
    LATE(8),
    NIGHT(8);

    private final int hours;

    ShiftType(int hours) {
        this.hours = hours;
    }

    public int getHours() {
        return hours;
    }
}
