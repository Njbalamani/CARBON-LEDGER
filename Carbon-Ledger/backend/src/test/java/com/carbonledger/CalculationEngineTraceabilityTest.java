package com.carbonledger;

import com.carbonledger.calculation.EmissionCalculationEngine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculationEngineTraceabilityTest {
    private final EmissionCalculationEngine engine = new EmissionCalculationEngine();

    @Test
    void sameInputsProduceSameResult() {
        var in = new EmissionCalculationEngine.CalcInput(1234.56, "kWh", 0.82, "kWh");
        var r1 = engine.calculate(in);
        var r2 = engine.calculate(in);
        assertEquals(r1.resultKgCo2e(), r2.resultKgCo2e(), 0.000001);
        assertEquals(r1.normalizedQuantity(), r2.normalizedQuantity(), 0.000001);
        assertEquals(r1.method(), r2.method());
    }

    @Test
    void roundingIsStable() {
        var r = engine.calculate(new EmissionCalculationEngine.CalcInput(1, "kWh", 0.3333333, "kWh"));
        assertEquals(0.333333, r.resultKgCo2e(), 0.0000001);
    }

    @Test
    void convertsLitresToLitresIdentity() {
        var r = engine.calculate(new EmissionCalculationEngine.CalcInput(10, "litre", 2.68, "litre"));
        assertEquals(26.8, r.resultKgCo2e(), 0.0001);
    }
}
