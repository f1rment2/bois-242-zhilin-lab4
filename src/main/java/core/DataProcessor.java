package core;

import java.util.*;

public class DataProcessor {

    private final int threshold;

    public DataProcessor() {
        this.threshold = 2;
    }

    public DataProcessor(int threshold) {
        this.threshold = threshold;
    }

    /**
     * Главный конвейер: String[] → обработка → String[]
     * Вариант 5: числа, встречающиеся >= n раз (по одному разу в результате)
     */
    public String[] processPipeline(String[] input) {
        List<Double> numbers = stringsToDoubles(input);
        List<Double> processed = processData(numbers);
        return doublesToStrings(processed);
    }

    /**
     * Вариант 5: возвращает числа, встречающиеся >= threshold раз,
     * по одному разу, в порядке первого появления.
     * Пример: ([7,2,3,2,2,6,5,7,8,8,3], 2) → [7, 2, 3, 8]
     */
    public List<Double> processData(List<Double> input) {
        Map<Double, Long> freq = new LinkedHashMap<>();
        for (Double num : input) {
            freq.merge(num, 1L, Long::sum);
        }
        List<Double> result = new ArrayList<>();
        for (Map.Entry<Double, Long> entry : freq.entrySet()) {
            if (entry.getValue() >= threshold) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    public List<Double> stringsToDoubles(String[] strings) {
        List<Double> result = new ArrayList<>();
        for (String s : strings) {
            if (s == null) continue;
            String trimmed = s.trim();
            if (trimmed.isEmpty()) continue;
            try {
                result.add(Double.parseDouble(trimmed));
            } catch (NumberFormatException e) {
                System.err.println("Пропущена строка (не число): \"" + trimmed + "\"");
            }
        }
        return result;
    }

    public String[] doublesToStrings(List<Double> doubles) {
        String[] result = new String[doubles.size()];
        for (int i = 0; i < doubles.size(); i++) {
            double val = doubles.get(i);
            if (val == Math.floor(val) && !Double.isInfinite(val)) {
                result[i] = String.valueOf((long) val);
            } else {
                result[i] = String.valueOf(val);
            }
        }
        return result;
    }
}