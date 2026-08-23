package java_eight.streamapi;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CountOccurrencesOfWords {
    public static void main(String[] args) {
        findOccurrences("Hi I Am Rajdeepak. And Rajdeepak is my name.");
    }

    private static void findOccurrences(String str) {
        str = str.chars()
                .mapToObj(c -> (char) c)
                .map(c-> Character.isAlphabetic(c) || Character.isWhitespace(c) ? String.valueOf(c) : "")
                .collect(Collectors.joining());

        Map<String, Long> collect = Arrays.stream(str.split(" ")).map(String::toLowerCase)
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        Collectors.counting()
                ))
                .entrySet().stream().filter(entry -> entry.getValue() > 1)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        System.out.println(collect);
    }
}
