package local.lunarplus.sort;

import java.text.Collator;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SortPlanTest {
    @Test void preservesEveryStackAndStableOrdering() {
        var random = new Random(912613);
        var collator = Collator.getInstance(Locale.GERMAN);
        collator.setStrength(Collator.SECONDARY);
        String[] pool = {"Ziegel", "Äpfel", "Erde", "Erde", "apfel", "Apfel", "Obsidian", null, null};
        for (int n = 0; n < 800; n++) {
            boolean include = (n & 1) == 0;
            int pivot = 27 + random.nextInt(9);
            var names = new String[36];
            Arrays.setAll(names, i -> random.nextBoolean() ? "Test" + i : pool[random.nextInt(pool.length)]);
            Integer[] actual = new Integer[36];
            Arrays.setAll(actual, i -> i);
            var expected = actual.clone();
            Arrays.sort(expected, 0, include ? 36 : 27, Comparator.comparing(i -> names[i], Comparator.nullsLast(collator)));
            var steps = SortPlan.swaps(names, Locale.GERMAN, include, pivot);
            assertTrue(steps.size() <= 54);
            for (int index : steps) {
                assertNotEquals(pivot, index);
                assertTrue(index >= 0 && index < (include ? 36 : 27));
                var temp = actual[pivot];
                actual[pivot] = actual[index];
                actual[index] = temp;
            }
            assertArrayEquals(expected, actual);
        }
    }

    @Test void fullAndEmpty() {
        var names = new String[36];
        assertTrue(SortPlan.swaps(names, Locale.US, true, 35).isEmpty());
        Arrays.setAll(names, i -> "Item" + (99 - i));
        for (int i : SortPlan.swaps(names, Locale.US, true, 34)) {
            var temp = names[34];
            names[34] = names[i];
            names[i] = temp;
        }
        for (int i = 0; i < 36; i++) assertEquals("Item" + (64 + i), names[i]);
        assertTrue(SortPlan.swaps(names, Locale.US, true, 35).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> SortPlan.swaps(names, Locale.US, true, 9));
    }
}
