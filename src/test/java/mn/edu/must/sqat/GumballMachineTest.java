package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class GumballMachineTest {

    @Test
    void init_positiveGumballs_IDLE() {
        GumballMachine m = new GumballMachine(3);
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void init_zeroGumballs_SOLD_OUT() {
        GumballMachine m = new GumballMachine(0);
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertFalse(m.hasCoin());
    }

    @Test
    void idle_insertCoin_toReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void idle_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(3, m.getGumballs());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(5, m.getGumballs());
    }

    @Test
    void ready_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.READY, m.getState());
        assertTrue(m.hasCoin());
    }

    @Test
    void ready_ejectCoin_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertFalse(m.hasCoin());
        assertEquals(3, m.getGumballs());
    }

    @Test
    void ready_turnCrank_manyLeft_toIdle() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void ready_turnCrank_lastOne_toSoldOut() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());
        assertFalse(m.hasCoin());
    }

    @Test
    void ready_refill_staysReady() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.READY, m.getState());
        assertEquals(5, m.getGumballs());
        assertTrue(m.hasCoin());
    }

    @Test
    void soldOut_insertCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOut_ejectCoin_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOut_turnCrank_ignored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertEquals(GumballMachine.State.SOLD_OUT, m.getState());
        assertEquals(0, m.getDispensed());
    }

    @Test
    void soldOut_refill_toIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertEquals(GumballMachine.State.IDLE, m.getState());
        assertEquals(2, m.getGumballs());
        assertFalse(m.hasCoin());
    }
        @Test
    void regression_insertCoin_turnCrank_lastGumball_keepsInvariantI3() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertEquals(m.getState() == GumballMachine.State.READY, m.hasCoin());
    }
}