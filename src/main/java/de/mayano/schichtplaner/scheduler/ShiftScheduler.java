package de.mayano.schichtplaner.scheduler;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ShiftScheduler {

    public Optional<ScheduleState> solve(List<Shift> shifts, List<Worker> workers) {
        Objects.requireNonNull(shifts, "shifts must not be null");
        Objects.requireNonNull(workers, "workers must not be null");

        ScheduleState state = new ScheduleState();
        boolean solved = backtrack(shifts, workers, state, 0);
        return solved ? Optional.of(state) : Optional.empty();
    }

    private boolean backtrack(List<Shift> shifts, List<Worker> workers, ScheduleState state, int index) {
        // Base case: all shifts have been assigned legally
        if (index == shifts.size()) {
            return true;
        }

        Shift currentShift = shifts.get(index);

        for (Worker worker : workers) {
            if (state.canAssign(worker, currentShift)) {
                state.assign(worker, currentShift);

                if (backtrack(shifts, workers, state, index + 1)) {
                    return true;
                }

                // Dead end reached downstream -> undo and try next worker
                state.unassign(currentShift);
            }
        }

        return false;
    }

    public static List<Shift> generateWeeklyShifts() {
        List<Shift> shifts = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            for (ShiftType type : ShiftType.values()) {
                shifts.add(new Shift(day, type));
            }
        }
        return shifts;
    }
}
