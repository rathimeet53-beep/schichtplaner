package de.mayano.schichtplaner.scheduler;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShiftSchedulerTest {

    @Test
    void solvesFullWeekOf21ShiftsWithRealisticHotelTeam() {
        List<Shift> weeklyShifts = ShiftScheduler.generateWeeklyShifts();
        Set<Shift> allShifts = new HashSet<>(weeklyShifts);

        // 21 shifts * 8h = 168 total hours needed across the week
        // Team capacity: 40 + 40 + 40 + 32 + 20 = 172 hours
        Worker anna = new Worker(1L, "Anna", 40, allShifts);
        Worker ben = new Worker(2L, "Ben", 40, allShifts);
        Worker clara = new Worker(3L, "Clara", 40, allShifts);
        Worker david = new Worker(4L, "David", 32, allShifts);

        // Werkstudent available on weekends and Tuesday
        Set<Shift> studentAvailability = Set.of(
                new Shift(DayOfWeek.TUESDAY, ShiftType.LATE),
                new Shift(DayOfWeek.SATURDAY, ShiftType.EARLY),
                new Shift(DayOfWeek.SATURDAY, ShiftType.LATE),
                new Shift(DayOfWeek.SUNDAY, ShiftType.EARLY),
                new Shift(DayOfWeek.SUNDAY, ShiftType.LATE)
        );
        Worker mayank = new Worker(5L, "Mayank", 20, studentAvailability);

        ShiftScheduler scheduler = new ShiftScheduler();
        Optional<ScheduleState> result = scheduler.solve(weeklyShifts, List.of(anna, ben, clara, david, mayank));

        assertTrue(result.isPresent(), "Should find a valid schedule for all 21 shifts");
        ScheduleState schedule = result.get();
        assertEquals(21, schedule.getAssignments().size());

        // Verify every worker stayed within their weekly hour limit
        for (Worker w : List.of(anna, ben, clara, david, mayank)) {
            assertTrue(schedule.getAssignedHours(w) <= w.getMaxHoursPerWeek(),
                    w.getName() + " exceeded max hours");
        }
    }

    @Test
    void backtracksWhenFirstWorkerChoiceCausesDeadEnd() {
        Shift monEarly = new Shift(DayOfWeek.MONDAY, ShiftType.EARLY);
        Shift tueEarly = new Shift(DayOfWeek.TUESDAY, ShiftType.EARLY);

        // Worker A can do BOTH Monday and Tuesday, but is capped at 8 hours
        Worker flexible = new Worker(1L, "Flexible", 8, Set.of(monEarly, tueEarly));
        // Worker B can ONLY do Monday (8h)
        Worker mondayOnly = new Worker(2L, "MondayOnly", 8, Set.of(monEarly));

        // If solver assigns 'flexible' to Monday first, Tuesday becomes impossible -> must backtrack!
        ShiftScheduler scheduler = new ShiftScheduler();
        Optional<ScheduleState> result = scheduler.solve(
                List.of(monEarly, tueEarly),
                List.of(flexible, mondayOnly)
        );

        assertTrue(result.isPresent());
        assertEquals(mondayOnly, result.get().getAssignments().get(monEarly));
        assertEquals(flexible, result.get().getAssignments().get(tueEarly));
    }

    @Test
    void returnsEmptyWhenScheduleIsImpossible() {
        Shift monEarly = new Shift(DayOfWeek.MONDAY, ShiftType.EARLY);
        Shift monLate = new Shift(DayOfWeek.MONDAY, ShiftType.LATE);

        // Only 1 worker available for 2 shifts on the same day -> impossible (max 1 shift/day)
        Worker solo = new Worker(1L, "Solo", 40, Set.of(monEarly, monLate));

        ShiftScheduler scheduler = new ShiftScheduler();
        Optional<ScheduleState> result = scheduler.solve(List.of(monEarly, monLate), List.of(solo));

        assertTrue(result.isEmpty());
    }
}
