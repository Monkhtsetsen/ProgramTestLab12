package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.*;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

/**
 * Хэсэг B: FSM-ийн шилжилт бүрд НЭГ тест (шилжилтийн 100% хамралт).
 * Тест бүр: тухайн төлөвт хүргэх бэлтгэл + event + assert.
 */
class GumballMachineTest {

    // ---------- Бэлтгэл (тухайн төлөвт хүргэх) ----------

    private GumballMachine idle(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        assertEquals(State.IDLE, m.getState());
        return m;
    }

    private GumballMachine ready(int gumballs) {
        GumballMachine m = idle(gumballs);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        return m;
    }

    private GumballMachine soldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        return m;
    }

    // ---------- Эхлэлийн шилжилтүүд ----------

    @Test
    void start_positiveGumballs_toIdle() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void start_zeroGumballs_toSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(0, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    // ---------- IDLE (4) ----------

    @Test
    void idle_insertCoin_toReady() {
        GumballMachine m = idle(3);
        assertTrue(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = idle(3);
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- READY (5) ----------

    @Test
    void ready_insertCoin_extraCoinReturned() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertEquals(State.READY, m.getState());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_ejectCoin_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertEquals(State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_turnCrank_manyGumballs_toIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_turnCrank_lastGumball_toSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
    }

    @Test
    void ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertEquals(State.READY, m.getState());
        assertEquals(5, m.getGumballs());
    }

    // ---------- SOLD_OUT (4) ----------

    @Test
    void soldOut_insertCoin_returned() {
        GumballMachine m = soldOut();
        assertFalse(m.insertCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOut_ejectCoin_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.ejectCoin());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
    }

    @Test
    void soldOut_turnCrank_ignored() {
        GumballMachine m = soldOut();
        assertFalse(m.turnCrank());
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_toIdle() {
        GumballMachine m = soldOut();
        assertTrue(m.refill(2));
        assertEquals(State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
    }

    // ---------- refill(n <= 0): өөрчлөлтгүй ----------

    @Test
    void any_refillNonPositive_ignored() {
        GumballMachine m = idle(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertEquals(State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
    }

    // ---------- Регресс (Хэсэг D): checker-ийн хамгийн богино сөрөг жишээ ----------

    /** gumballs=1, [insertCoin, turnCrank] -> SOLD_OUT боловч hasCoin=true үлдсэн (I3 зөрчил). */
    @Test
    void regression_lastGumball_coinConsumed() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin(), "SOLD_OUT болсон ч зоос машинд үлдсэн (I3: hasCoin <=> READY)");
    }
}
