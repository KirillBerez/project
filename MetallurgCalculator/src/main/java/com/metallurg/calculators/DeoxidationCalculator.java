package com.metallurg.calculators;

import java.util.HashMap;
import java.util.Map;

public class DeoxidationCalculator {

    public CalculationResult calculate(double steelWeight, double initialOxygen,
                                       double targetOxygen, String deoxidizerType,
                                       double efficiency) {

        CalculationResult result = new CalculationResult();

        // Конвертация тонн в килограммы
        double steelWeightKg = steelWeight * 1000;

        // 1. Расчет кислорода для удаления (кг)
        double oxygenToRemove = steelWeightKg * (initialOxygen - targetOxygen) / 100;
        result.setOxygenToRemove(oxygenToRemove);

        // 2. Получение стехиометрического коэффициента
        double stoichiometricFactor = getStoichiometricFactor(deoxidizerType);

        // 3. Расчет количества раскислителя (кг)
        double deoxidizerAmount = oxygenToRemove * stoichiometricFactor / (efficiency / 100);
        result.setDeoxidizerAmount(deoxidizerAmount);

        // 4. Расчет теплового эффекта (°C)
        double heatEffect = getHeatEffect(deoxidizerType); // кДж/кг
        double temperatureChange = (deoxidizerAmount * heatEffect) / (steelWeightKg * 0.8);
        result.setTemperatureChange(temperatureChange);

        // 5. Расчет стоимости (руб)
        double cost = deoxidizerAmount * getPricePerKg(deoxidizerType);
        result.setCost(cost);

        return result;
    }

    public Map<String, Double> calculateAlloying(double steelWeight,
                                                 Map<String, Double> targetComposition,
                                                 Map<String, Double> currentComposition,
                                                 Map<String, Double> recoveryRates) {
        Map<String, Double> additions = new HashMap<>();
        double steelWeightKg = steelWeight * 1000;

        for (String element : targetComposition.keySet()) {
            double target = targetComposition.get(element);
            double current = currentComposition.getOrDefault(element, 0.0);
            double recovery = recoveryRates.getOrDefault(element, 90.0) / 100;

            if (target > current) {
                double addition = steelWeightKg * (target - current) / 100;
                addition = addition / recovery;
                additions.put(element, addition);
            }
        }

        return additions;
    }

    private double getStoichiometricFactor(String deoxidizer) {
        switch (deoxidizer.toUpperCase()) {
            case "AL": return 0.889;  // 2Al + 3O = Al₂O₃
            case "SI": return 0.467;  // Si + 2O = SiO₂
            case "MN": return 0.348;  // Mn + O = MnO
            case "CA": return 0.714;  // Ca + O = CaO
            default: return 0.5;
        }
    }

    private double getHeatEffect(String deoxidizer) {
        switch (deoxidizer.toUpperCase()) {
            case "AL": return 31000.0;  // кДж/кг
            case "SI": return 28000.0;
            case "MN": return 6500.0;
            case "CA": return 32000.0;
            default: return 20000.0;
        }
    }

    private double getPricePerKg(String deoxidizer) {
        switch (deoxidizer.toUpperCase()) {
            case "AL": return 150.0;  // руб/кг
            case "SI": return 80.0;
            case "MN": return 60.0;
            case "CA": return 120.0;
            default: return 100.0;
        }
    }

    // Вспомогательный класс для хранения результатов
    public static class CalculationResult {
        private double oxygenToRemove;
        private double deoxidizerAmount;
        private double temperatureChange;
        private double cost;

        public double getOxygenToRemove() { return oxygenToRemove; }
        public void setOxygenToRemove(double oxygenToRemove) { this.oxygenToRemove = oxygenToRemove; }

        public double getDeoxidizerAmount() { return deoxidizerAmount; }
        public void setDeoxidizerAmount(double deoxidizerAmount) { this.deoxidizerAmount = deoxidizerAmount; }

        public double getTemperatureChange() { return temperatureChange; }
        public void setTemperatureChange(double temperatureChange) { this.temperatureChange = temperatureChange; }

        public double getCost() { return cost; }
        public void setCost(double cost) { this.cost = cost; }
    }
}