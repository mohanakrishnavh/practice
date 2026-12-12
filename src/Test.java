import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Test {
    static List<List<Character>> combinations(Map<Integer, List<Character>> numbersToLetters) {
        List<List<Character>> result = new ArrayList<>();
        int idx = 0;
        List<Character> combination = new ArrayList<>();
        for (Map.Entry<Integer, List<Character>> entry: numbersToLetters.entrySet()) {
            if (idx == 0) {
                combination = new ArrayList<>();
                result.add(combination);
                idx++;
            }

            combinationsHelper(entry.getValue(), combination);
        }

        return result;
    }

    // (z, f). [] => [z], [f]
    // (h, g, i) [[z][f]] => [zh], [zg], [zi]
    static void combinationsHelper(List<Character> letters, List<Character> combination) {
        for (int i = 0; i < letters.size(); i++) {
            for (int j = 0; j < combination.size(); j++) {
                combination.add(letters.get(i));
            }
        }
    }

    public static void main(String[] args) {
        // Two digits: (z, f) x (h, g, i)
        Map<Integer, List<Character>> twoDigits = new LinkedHashMap<>();
        twoDigits.put(1, Arrays.asList('z', 'f'));
        twoDigits.put(2, Arrays.asList('h', 'g', 'i'));
        check("two digits", combinations(twoDigits), Arrays.asList(
                Arrays.asList('z', 'h'), Arrays.asList('z', 'g'), Arrays.asList('z', 'i'),
                Arrays.asList('f', 'h'), Arrays.asList('f', 'g'), Arrays.asList('f', 'i')));

        // Single digit: each letter is its own combination
        Map<Integer, List<Character>> oneDigit = new LinkedHashMap<>();
        oneDigit.put(1, Arrays.asList('a', 'b'));
        check("one digit", combinations(oneDigit), Arrays.asList(
                Arrays.asList('a'), Arrays.asList('b')));

        // Three digits: 2 x 1 x 2 = 4 combinations
        Map<Integer, List<Character>> threeDigits = new LinkedHashMap<>();
        threeDigits.put(1, Arrays.asList('a', 'b'));
        threeDigits.put(2, Arrays.asList('c'));
        threeDigits.put(3, Arrays.asList('d', 'e'));
        check("three digits", combinations(threeDigits), Arrays.asList(
                Arrays.asList('a', 'c', 'd'), Arrays.asList('a', 'c', 'e'),
                Arrays.asList('b', 'c', 'd'), Arrays.asList('b', 'c', 'e')));

        // Empty input: no combinations
        check("empty map", combinations(new LinkedHashMap<>()), new ArrayList<>());
    }

    static void check(String name, List<List<Character>> actual, List<List<Character>> expected) {
        String status = actual.equals(expected) ? "PASS" : "FAIL";
        System.out.println(status + " " + name + " -> expected " + expected + ", got " + actual);
    }
}
