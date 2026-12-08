package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] START = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0: m.insertCoin(); break;
            case 1: m.ejectCoin(); break;
            case 2: m.turnCrank(); break;
            default: m.refill(2); break;
        }
    }

    static String violated(GumballMachine m) {
        if (m.getGumballs() < 0) return "I1";
        if ((m.getState() == GumballMachine.State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2";
        if (m.hasCoin() != (m.getState() == GumballMachine.State.READY)) return "I3";
        return null;
    }

    @Test
    void allShortSequencesKeepInvariants() {
        int total = 0;
        int violations = 0;
        String shortest = null;
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = (int) Math.pow(EVENTS.length, depth);
            for (int start : START) {
                for (int code = 0; code < count; code++) {
                    int[] digits = new int[depth];
                    int c = code;
                    for (int i = depth - 1; i >= 0; i--) {
                        digits[i] = c % EVENTS.length;
                        c /= EVENTS.length;
                    }
                    GumballMachine m = new GumballMachine(start);
                    StringBuilder seq = new StringBuilder();
                    for (int i = 0; i < depth; i++) {
                        apply(m, digits[i]);
                        seq.append(i == 0 ? "" : " -> ").append(EVENTS[digits[i]]);
                    }
                    total++;
                    String inv = violated(m);
                    if (inv != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = "start=" + start + ", sequence=[" + seq + "], violated=" + inv;
                        }
                    }
                }
            }
        }
        System.out.println("TOTAL=" + total + " (without empty: " + (total - START.length) + ")");
        System.out.println("VIOLATIONS=" + violations);
        System.out.println("SHORTEST=" + shortest);
        assertEquals(0, violations, "shortest counterexample: " + shortest);
    }
}