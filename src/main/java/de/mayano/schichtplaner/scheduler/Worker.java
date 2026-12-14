package de.mayano.schichtplaner.scheduler;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;


public class Worker {



        private final Long id;
        private final String name;
        private final int maxHoursPerWeek;
        private final Set<Shift> availableShifts;

        public Worker(Long id, String name, int maxHoursPerWeek, Set<Shift> availableShifts) {
            this.id = Objects.requireNonNull(id, "id must not be null");
            this.name = Objects.requireNonNull(name, "name must not be null");
            if (maxHoursPerWeek <= 0) {
                throw new IllegalArgumentException("maxHoursPerWeek must be positive");
            }
            this.maxHoursPerWeek = maxHoursPerWeek;
            this.availableShifts = Set.copyOf(Objects.requireNonNull(availableShifts, "availableShifts must not be null"));
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getMaxHoursPerWeek() {
            return maxHoursPerWeek;
        }

        public Set<Shift> getAvailableShifts() {
            return availableShifts;
        }

        public boolean isAvailableFor(Shift shift) {
            return availableShifts.contains(shift);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Worker worker)) return false;
            return Objects.equals(id, worker.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return name + " (max " + maxHoursPerWeek + "h)";
        }
    }


