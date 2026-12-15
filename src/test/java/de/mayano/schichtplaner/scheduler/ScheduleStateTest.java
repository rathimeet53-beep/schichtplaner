package de.mayano.schichtplaner.scheduler;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleStateTest {

    @Test
    void enforcesAvailabilityHourCapsSingleShiftPerDayAndUnassign() {
        Shift monEarly = new Shift(DayOfWeek.MONDAY, ShiftType.EARLY);
        Shift monLate = new Shift(DayOfWeek.MONDAY, ShiftType.LATE);
        Shift tueEarly = new Shift(DayOfWeek.TUESDAY, ShiftType.EARLY);
        Shift wedEarly = new Shift(DayOfWeek.WEDNESDAY, ShiftType.EARLY);

        // Worker available for 3 shifts (24h total), but capped at 16h/week
        Worker max = new Worker(1L, "Max", 16, Set.of(monEarly, monLate, tueEarly));
        ScheduleState state = new ScheduleState();

        // 1. Valid assignment works and tracks hours
        assertTrue(state.canAssign(max, monEarly));
        state.assign(max, monEarly);
        assertEquals(8, state.getAssignedHours(max));

        // 2. Same-day double-booking is blocked (Rule 4)
        assertFalse(state.canAssign(max, monLate));

        // 3. Unavailable shift is blocked (Rule 2)
        assertFalse(state.canAssign(max, wedEarly));

        // 4. Second shift on Tuesday reaches 16h cap (Rule 3)
        assertTrue(state.canAssign(max, tueEarly));
        state.assign(max, tueEarly);
        assertEquals(16, state.getAssignedHours(max));

        // 5. Unassigning refunds hours properly for backtracking
        state.unassign(monEarly);
        assertEquals(8, state.getAssignedHours(max));
        assertTrue(state.canAssign(max, monLate));
    }
}
