package de.mayano.schichtplaner.scheduler;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ScheduleState {
    private final Map<Shift, Worker> assignments = new HashMap<>();
    private final Map<Worker, Integer> assignedHours = new HashMap<>();

    public boolean canAssign(Worker worker, Shift shift) {
        Objects.requireNonNull(worker, "worker must not be null");
        Objects.requireNonNull(shift, "shift must not be null");

        // Rule 1: Shift must still be unassigned
        if (assignments.containsKey(shift)) {
            return false;
        }

        // Rule 2: Worker must be available for this specific day + shift type
        if (!worker.isAvailableFor(shift)) {
            return false;
        }

        // Rule 3: Adding this shift must not exceed the worker's weekly hour cap
        int currentHours = assignedHours.getOrDefault(worker, 0);
        if (currentHours + shift.getDurationHours() > worker.getMaxHoursPerWeek()) {
            return false;
        }

        // Rule 4: Worker cannot work two shifts on the same day
        for (Map.Entry<Shift, Worker> entry : assignments.entrySet()) {
            if (entry.getValue().equals(worker) && entry.getKey().getDay() == shift.getDay()) {
                return false;
            }
        }

        return true;
    }

    public void assign(Worker worker, Shift shift) {
        if (!canAssign(worker, shift)) {
            throw new IllegalStateException("Cannot assign " + worker + " to " + shift);
        }
        assignments.put(shift, worker);
        int currentHours = assignedHours.getOrDefault(worker, 0);
        assignedHours.put(worker, currentHours + shift.getDurationHours());
    }

    public void unassign(Shift shift) {
        Worker worker = assignments.remove(shift);
        if (worker != null) {
            int updatedHours = assignedHours.getOrDefault(worker, 0) - shift.getDurationHours();
            if (updatedHours <= 0) {
                assignedHours.remove(worker);
            } else {
                assignedHours.put(worker, updatedHours);
            }
        }
    }

    public int getAssignedHours(Worker worker) {
        return assignedHours.getOrDefault(worker, 0);
    }

    public Map<Shift, Worker> getAssignments() {
        return Collections.unmodifiableMap(assignments);
    }
}
