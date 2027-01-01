package local.lunarplus.sort;

import java.text.Collator;
import java.util.*;

public final class SortPlan {
    private SortPlan() {}

    /** Slot indices are in visual order, three rows followed by the hotbar.
     * Each step exchanges one position with a single ordinary hotbar slot.
     * Moving along permutation cycles leaves the cursor empty even on interruption.
     */
    public static List<Integer> swaps(String[] names, Locale locale, boolean includeBar, int pivot) {
        if (names.length != 36 || pivot < 27 || pivot >= 36) throw new IllegalArgumentException();
        int count = includeBar ? 36 : 27;
        var compare = Collator.getInstance(locale);
        compare.setStrength(Collator.SECONDARY);
        Integer[] order = new Integer[count];
        Arrays.setAll(order, i -> i);
        Arrays.sort(order, Comparator.comparing(i -> names[i], Comparator.nullsLast(compare)));
        int[] dest = new int[36];
        Arrays.setAll(dest, i -> i);
        for (int i = 0; i < count; i++) dest[order[i]] = i;

        var result = new ArrayList<Integer>();
        boolean[] visited = new boolean[36];
        for (int n = -1; n < count; n++) {
            int start = n < 0 ? pivot : n;
            if (visited[start] || dest[start] == start) continue;
            if (start != pivot) result.add(start);
            int i = start;
            do {
                visited[i] = true;
                i = dest[i];
                if (i != pivot) result.add(i);
            } while (i != start);
        }
        return result;
    }
}
