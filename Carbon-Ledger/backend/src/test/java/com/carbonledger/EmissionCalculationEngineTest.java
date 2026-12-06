package com.carbonledger;

import com.carbonledger.calculation.EmissionCalculationEngine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmissionCalculationEngineTest {
    private final EmissionCalculationEngine engine = new EmissionCalculationEngine();

    @Test
    void calculatesKgCo2e() {
        var r = engine.calculate(new EmissionCalculationEngine.CalcInput(100.0, "kWh", 0.71, "kWh"));
        assertEquals(71.0, r.resultKgCo2e(), 0.0001);
        assertEquals("ACTIVITY_X_FACTOR", r.method());
    }

    @Test
    void convertsUnits() {
        var r = engine.calculate(new EmissionCalculationEngine.CalcInput(1.5, "MWh", 0.71, "kWh"));
        assertEquals(1500.0, r.normalizedQuantity(), 0.0001);
        assertEquals(1065.0, r.resultKgCo2e(), 0.001);
    }

    @Test
    void rejectsIncompatibleUnits() {
        assertThrows(RuntimeException.class, () -> engine.calculate(new EmissionCalculationEngine.CalcInput(10, "kg", 2.0, "kWh")));
    }

    @Test
    void rejectsNegativeQuantity() {
        assertThrows(RuntimeException.class, () -> engine.calculate(new EmissionCalculationEngine.CalcInput(-1, "kWh", 0.7, "kWh")));
    }
}
