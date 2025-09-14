package sorting;

import java.util.*;

public class Main {
    public static void main(final String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Long> numberArrayList = new ArrayList<>();

        while (scanner.hasNextLong()) {
            long number = scanner.nextLong();
            // write your code here
            numberArrayList.add(number);
        }
        numberArrayList.sort(Comparator.naturalOrder());
        int arrayLength = numberArrayList.size();
        long max = numberArrayList.getLast();
        long maxOccurences = numberArrayList
                .stream()
                .filter(i -> i == max)
                .count();

        System.out.printf("Total numbers: %d.%n" +
                "The greatest number: %d (%d time(s)).",
                arrayLength,
                max,
                maxOccurences);
    }

}
