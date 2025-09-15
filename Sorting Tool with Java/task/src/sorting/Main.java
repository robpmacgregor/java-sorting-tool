package sorting;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

interface Parsable {
    void addFromString(String s);
    void sort(String sortingType);
    String output();
}

abstract class DataTypeParser<T extends Comparable<? super T>> implements Parsable{
    protected ArrayList<T> list = new ArrayList<>();
    protected ArrayList<Map.Entry<T, Long[]>> sortedByCount = new ArrayList<>();
    protected String sortingType = "natural";
    protected String outputType = "numbers";

    abstract public void addValue(T value);
    abstract protected T parse(String s);

    public final void addFromString(String s) {
        addValue(parse(s));
    }

    public int getCount() {
        return list.size();
    }

    public T getMax() {
        return list.getLast();
    }

    public long getMaxCount() {
        return list
                .stream()
                .filter(i-> i== getMax())
                .count();
    }

    public long getMaxPercentage() {
        return (int) ((double) getMaxCount() / getCount() * 100);
    }

    public void sort(String sortingType) {
        this.sortingType = sortingType;
        if (this.sortingType.equals("byCount")) {
            sortByCount();
        } else {
            sortByNaturalOrder();
        }
    }

    public String output() {
        String output = "";
        if (sortingType.equals("natural")) {
            output = String.format("Total %s: %d.%n" +
                            "Sorted data: %s",
                    outputType,
                    getCount(),
                    getList().stream()
                            .map(String::valueOf)
                            .reduce("", (acc, nxt) -> acc + nxt + (outputType.equals("lines") ? "\n" : " "))
            );
        } else {
            output = String.format("Total %s: %d.%n" +
                            "%s",
                    outputType,
                    getCount(),
                    getSortByCount()
                            .stream()
                            .map(entry -> String.valueOf(entry.getKey()) + ": " + entry.getValue()[0] + " times, " + entry.getValue()[1] +"%")
                            .reduce("", (acc, nxt) -> acc + nxt + "\n")

            ).trim();
        }
        return output;
    }
    abstract protected void sortByNaturalOrder();

    protected ArrayList<T> getList() {
        return list;
    }

    protected ArrayList<Map.Entry<T, Long[]>> getSortByCount() {
        return sortedByCount;
    }

    protected void sortByCount() {
         sortedByCount = list.stream()
        .collect(Collectors.collectingAndThen(
                Collectors.groupingBy(Function.identity(),Collectors.counting()),
                m -> m.entrySet().stream()
                        .map(e -> {
                            long percent = (int) ((double) e.getValue() / getCount() * 100);
                            return new AbstractMap.SimpleEntry<>(e.getKey(), new Long[]{e.getValue(), percent});
                        })
                        .collect(Collectors.toCollection(ArrayList::new))

        ));
         sortedByCount.sort((ent1, ent2) -> ent2.getValue()[0] < ent1.getValue()[0] ? 1 :ent2.getValue()[0] > ent1.getValue()[0] ? -1 : ent1.getKey().compareTo(ent2.getKey()));
    }
}

class LongParser extends DataTypeParser<Long> {

    @Override
    protected Long parse(String s) {
        return Long.valueOf(s);
    }

    @Override
    public void addValue(Long value) {
        list.add(value);
    }

    @Override
    public void sortByNaturalOrder() {
        list.sort(Comparator.naturalOrder());
    }
}

class IntegerParser extends DataTypeParser<Integer> {

    @Override
    protected Integer parse(String s) {
        return Integer.valueOf(s);
    }

    @Override
    public void addValue(Integer value) {
        list.add(value);
    }

    @Override
    public void sortByNaturalOrder() {
        list.sort(Comparator.naturalOrder());
    }
}

class LineParser extends DataTypeParser<String> {
    protected String outputType = "line";

    @Override
    protected String parse(String s) {
        return s;
    }

    @Override
    public void addValue(String value) {
        list.add(value);
    }

    @Override
    public void sortByNaturalOrder() {
        list.sort((fst, snd) -> Integer.compare(fst.length(), snd.length()));
    }
}

class WordParser extends DataTypeParser<String> {

    protected String outputType = "word";

    @Override
    protected String parse(String s) {
        return s;
    }

    @Override
    public void addValue(String value) {
        list.add(value);
    }
    @Override
    public void sortByNaturalOrder() {
        list.sort((fst, snd) -> Integer.compare(fst.length(), snd.length()));
    }
}

public class Main {
    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> argMap = new HashMap<>(Map.of());

        for (int i = 0; i < args.length; i += 2) {
            if (args[i].startsWith("-")) {
                argMap.put(args[i], args[i+1]);
            }
        }
        return argMap;
    }
    public static void main(final String[] args) {
        Map<String, String> argsMap = parseArgs(args);

        String dataType = argsMap.getOrDefault("-dataType", "word");
        String sortingType = argsMap.getOrDefault("-sortingType", "natural");

        parse(dataType, sortingType);

    }

    private static void parse(String dataType, String sortingType) {

        Parsable parser;
        Scanner scanner = new Scanner(System.in);

        if (dataType.equals("line")) {
            parser = new LineParser();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                parser.addFromString(line);
            }
        } else if (dataType.equals("long")) {
            parser = new LongParser();
            while (scanner.hasNextLong()) {
                long number = scanner.nextLong();
                parser.addFromString(String.valueOf(number));
            }
        } else if (dataType.equals("integers")) {
            parser = new IntegerParser();
            while (scanner.hasNext()) {
                int number = scanner.nextInt();
                parser.addFromString(String.valueOf(number));
            }
        } else {
            parser = new WordParser();
            while (scanner.hasNext()) {
                String word = scanner.next();
                parser.addFromString(word);
            }
        }

        parser.sort(sortingType);
        System.out.println(parser.output());
    }
}
