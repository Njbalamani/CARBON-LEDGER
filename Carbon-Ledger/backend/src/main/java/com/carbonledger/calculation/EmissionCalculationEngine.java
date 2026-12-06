package com.carbonledger.calculation;

import com.carbonledger.common.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

@Component
public class EmissionCalculationEngine {

    private static final Map<String, Double> TO_BASE = Map.ofEntries(
            Map.entry("kg", 1.0),
            Map.entry("g", 0.001),
            Map.entry("t", 1000.0),
            Map.entry("tonne", 1000.0),
            Map.entry("tonnes", 1000.0),
            Map.entry("l", 1.0),
            Map.entry("litre", 1.0),
            Map.entry("litres", 1.0),
            Map.entry("liter", 1.0),
            Map.entry("liters", 1.0),
            Map.entry("m3", 1.0),
            Map.entry("kwh", 1.0),
            Map.entry("mwh", 1000.0),
            Map.entry("gwh", 1_000_000.0),
            Map.entry("km", 1.0),
            Map.entry("mile", 1.60934),
            Map.entry("miles", 1.60934),
            Map.entry("tkm", 1.0),
            Map.entry("passenger-km", 1.0),
            Map.entry("pkm", 1.0)
    );

    public record CalcInput(double quantity, String quantityUnit, double factorValue, String factorUnit) {}
    public record CalcResult(double normalizedQuantity, String normalizedUnit, double factorValueUsed, double resultKgCo2e, String method) {}

    public CalcResult calculate(CalcInput input) {
        if (input.quantity() < 0) throw new BadRequestException("Quantity must not be negative");
        if (input.factorValue() < 0) throw new BadRequestException("Factor value must not be negative");
        String qUnit = norm(input.quantityUnit());
        String fUnit = norm(input.factorUnit());
        double normalized = convert(input.quantity(), qUnit, fUnit);
        double result = normalized * input.factorValue();
        // round to 6 decimals for stable reproducibility
        result = Math.round(result * 1_000_000d) / 1_000_000d;
        normalized = Math.round(normalized * 1_000_000d) / 1_000_000d;
        return new CalcResult(normalized, fUnit, input.factorValue(), result, "ACTIVITY_X_FACTOR");
    }

    public double convert(double value, String from, String to) {
        String f = norm(from);
        String t = norm(to);
        if (f.equals(t)) return value;
        // handle compound like kgco2e per kwh is not a unit conversion; we only convert activity units
        Double fromBase = TO_BASE.get(f);
        Double toBase = TO_BASE.get(t);
        if (fromBase == null || toBase == null) {
            throw new BadRequestException("Unsupported or mismatched unit conversion: " + from + " -> " + to);
        }
        // both are in same dimension family? simple heuristic: energy/volume/mass/distance groups
        if (!sameFamily(f, t)) {
            throw new BadRequestException("Incompatible units: " + from + " and " + to);
        }
        double inBase = value * fromBase;
        return inBase / toBase;
    }

    private boolean sameFamily(String a, String b) {
        return family(a) == family(b);
    }

    private int family(String u) {
        return switch (u) {
            case "kg", "g", "t", "tonne", "tonnes" -> 1;
            case "l", "litre", "litres", "liter", "liters", "m3" -> 2;
            case "kwh", "mwh", "gwh" -> 3;
            case "km", "mile", "miles" -> 4;
            case "tkm" -> 5;
            case "passenger-km", "pkm" -> 6;
            default -> -99;
        };
    }

    private String norm(String u) {
        if (u == null) throw new BadRequestException("Unit is required");
        return u.trim().toLowerCase(Locale.ROOT);
    }
}
