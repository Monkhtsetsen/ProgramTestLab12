package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг C: мини bounded model checker.
 * Гүн 0..MAX_DEPTH хүртэлх БҮХ event-ийн дарааллыг эхний бохь {0, 1, 3} бүрээс
 * гүйцэтгэж, дараалал бүрийн дараа I1–I3 инвариантыг шалгана.
 * Гүнийг өсгөж хайдаг (iterative deepening) тул эхний олдсон зөрчил = хамгийн богино.
 */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIAL = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int e) {
        switch (e) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    /** Зөрчсөн инвариантын нэр, зөрчилгүй бол null. */
    static String violated(GumballMachine m) {
        if (!(m.getGumballs() >= 0)) return "I1: gumballs >= 0";
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) return "I2: SOLD_OUT <=> gumballs == 0";
        if (m.hasCoin() != (m.getState() == State.READY)) return "I3: hasCoin <=> READY";
        return null;
    }

    @Test
    void allSequencesUpToDepth5_keepInvariants() {
        int checked = 0, violations = 0;
        String shortest = null;
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            int count = (int) Math.pow(EVENTS.length, depth);
            for (int init : INITIAL) {
                for (int code = 0; code < count; code++) {
                    GumballMachine m = new GumballMachine(init);
                    List<String> seq = new ArrayList<>();
                    for (int i = 0, c = code; i < depth; i++, c /= EVENTS.length) {
                        apply(m, c % EVENTS.length);
                        seq.add(EVENTS[c % EVENTS.length]);
                    }
                    checked++;
                    String bad = violated(m);
                    if (bad != null) {
                        violations++;
                        if (shortest == null) {
                            shortest = "gumballs=" + init + " " + seq + " -> " + bad
                                    + " (state=" + m.getState() + ", hasCoin=" + m.hasCoin()
                                    + ", gumballs=" + m.getGumballs() + ")";
                        }
                    }
                }
            }
        }
        System.out.println("Шалгасан дараалал (гүн 0.." + MAX_DEPTH + ", эхлэл " + INITIAL.length + "): " + checked);
        System.out.println("Зөрчилтэй дараалал: " + violations);
        System.out.println(shortest == null
                ? "Гүн " + MAX_DEPTH + " хүртэл зөрчилгүй."
                : "Хамгийн богино сөрөг жишээ: " + shortest);
        assertEquals(0, violations, "Инвариант зөрчигдсөн. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}
