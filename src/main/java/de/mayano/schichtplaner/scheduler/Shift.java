package de.mayano.schichtplaner.scheduler;
import java.time.DayOfWeek;
import java.util.Objects;
public class Shift {
        private final DayOfWeek day;
        private final ShiftType type;

        public Shift(DayOfWeek day, ShiftType type) {
            this.day = Objects.requireNonNull(day, "day must not be null");
            this.type = Objects.requireNonNull(type, "type must not be null");
        }

        public DayOfWeek getDay() {
            return day;
        }

        public ShiftType getType() {
            return type;
        }

        public int getDurationHours() {
            return type.getHours();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Shift shift)) return false;
            return day == shift.day && type == shift.type;
        }

        @Override
        public int hashCode() {
            return Objects.hash(day, type);
        }

        @Override
        public String toString() {
            return day + "_" + type;
        }
    }


