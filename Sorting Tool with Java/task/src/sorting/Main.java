package sorting;

import java.util.*;
interface Parsable {
    void addFromString(String s);
    void sort();
    String output();
}

abstract class DataTypeParser<T> implements Parsable{
    ArrayList<T> list = new ArrayList<>();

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
    abstract public void sort();

    abstract public String output();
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
    public void sort() {
        list.sort(Comparator.naturalOrder());
    }

    @Override
    public String output() {
        return String.format("Total numbers: %d.%n" +
                        "The greatest number: %d (%d time(s), %d%%).",
                getCount(),
                getMax(),
                getMaxCount(),
                getMaxPercentage()
        );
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
    public void sort() {
        list.sort(Comparator.naturalOrder());
    }

    @Override
    public String output() {
        sort();
        return String.format("Total numbers: %d.%n" +
                        "Sorted data: %s",
                getCount(),
                list.stream()
                        .map(String::valueOf)
                        .reduce("",(acc, next) -> acc + next + " "));
    }
}

class LineParser extends DataTypeParser<String> {

    @Override
    protected String parse(String s) {
        return s;
    }

    @Override
    public void addValue(String value) {
        list.add(value);
    }

    @Override
    public void sort() {
        list.sort((fst, snd) -> Integer.compare(fst.length(), snd.length()));
    }

    @Override
    public String output() {
        return String.format("Total lines: %d.%n" +
                        "The longest line:%n" +
                        "%s%n" +
                        "(%d time(s), %d%%).",
                getCount(),
                getMax(),
                getMaxCount(),
                getMaxPercentage()
        );
    }
}

class WordParser extends DataTypeParser<String> {

    @Override
    protected String parse(String s) {
        return s;
    }

    @Override
    public void addValue(String value) {
        list.add(value);
    }
    @Override
    public void sort() {
        list.sort((fst, snd) -> Integer.compare(fst.length(), snd.length()));
    }

    @Override
    public String output() {
        return String.format("Total words: %d.%n" +
                        "The longest word: %s (%d time(s), %d%%).",
                getCount(),
                getMax(),
                getMaxCount(),
                getMaxPercentage()
        );
    }

}

public class Main {
    public static void main(final String[] args) {
        if (Arrays.asList(args).contains("-sortIntegers")) {
            parse("integers");
        } else if(args.length == 0 || args[0].equals("-dataType")) {
            parse(args.length == 0 ? "word" : args[1]);
        }
    }

    private static void parse(String dataType) {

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

        parser.sort();
        System.out.println(parser.output());
    }
}
