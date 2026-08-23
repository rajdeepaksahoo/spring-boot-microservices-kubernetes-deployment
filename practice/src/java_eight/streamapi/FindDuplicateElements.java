package java_eight.streamapi;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class FindDuplicateElements {
    static void main() {
        var l = List.of(1,2,1,4,6,3,2,1,3,5,9,8,9);
        findDuplicateElement(l);
        getFrequency(l);
    }

    private static void getFrequency(List<Integer> l) {
        if (l==null || l.isEmpty()){
            System.out.println("Empty List");
            return;
        }

        Map<Integer, Long> collect = l.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        System.out.println(collect);
    }

    private static void findDuplicateElement(List<Integer> integers) {

        if(integers == null || integers.isEmpty()) {
            System.out.println("No duplicate elements found.");
            return;
        }

        integers.stream()
                .filter(integer -> Collections.frequency(integers,integer)>1)
                .collect(Collectors.toSet())
                .forEach(System.out::println);
    }
}
