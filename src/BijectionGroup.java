import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BijectionGroup {
    public static <T> Set<Function<T,T>> bijectionsOf(Set<T> domain) {
        List<T> domlist = new ArrayList<>(domain);
        List<List<T>> resultlist = Permute(domlist);
        return resultlist.stream().map(x ->
                (Function<T, T>) y -> x.get(domlist.indexOf(y))).collect(Collectors.toSet());
    }
    private static <T> List<List<T>> Permute(List<T> dom){
        List<List<T>> bijections = new ArrayList<>();
        if (dom.size() == 1) {
            bijections.add(new ArrayList<>(dom));
            return bijections;
        }
        List<T> rem = new ArrayList<>(dom);
        rem.remove(0);
        List<List<T>> temp = Permute(rem);
        for (List<T> bijection : temp) {
            for (int j = 0; j <= bijection.size(); j++) {
                List<T> newBi = new ArrayList<>(bijection);
                newBi.add(j, dom.get(0));
                bijections.add(newBi);
            }
        }
        return bijections;
    }
    public static <T> Group<Function<T,T>> bijectionGroup(Set<T> list){
        return new Group<>() {
            @Override
            public Function<T, T> binaryOperation(Function<T, T> one, Function<T, T> other) {
                return one.compose(other);
            }
            @Override
            public Function<T, T> identity() {
                return Function.identity();
            }
            @Override
            public Function<T, T> inverseOf(Function<T, T> func) {
                return t -> {
                    for (T element : list) {
                        if (func.apply(element).equals(t)) {
                            return element;
                        }
                    }
                    return null;
                };
            }
        };
    }

    public static void main(String... args) {
        Set<Integer> a_few = Stream.of(1, 2, 3).collect(Collectors.toSet());
        Group<Function<Integer, Integer>> g = bijectionGroup(a_few);
        Set<Function<Integer, Integer>> bijections = bijectionsOf(a_few);
        bijections.forEach(aBijection -> {
            a_few.forEach(n -> System.out.printf("%d --> %d; ", n, aBijection.apply(n)));
            System.out.println();
        });
        Function<Integer, Integer> f1 = bijectionsOf(a_few).stream().findFirst().get();
        Function<Integer, Integer> f2 = g.inverseOf(f1);
        Function<Integer, Integer> id = g.identity();
        Function<Integer, Integer> x = g.exponent(f2, 4);
        System.out.println("f1:");
        for (int i = 1; i <= a_few.size(); i++) {
            System.out.printf("%d --> %d; ", i, f1.apply(i));
        }
        System.out.println();
        System.out.println("f2:");
        for (int i = 1; i <= a_few.size(); i++) {
            System.out.printf("%d --> %d; ", i, f2.apply(i));
        }
        System.out.println();

        System.out.println("id:");
        for (int i = 1; i <= a_few.size(); i++) {
            System.out.printf("%d --> %d; ", i, id.apply(i));
        }
        System.out.println();
        System.out.println("exponent:");
        for (int i = 1; i <= a_few.size(); i++) {
            System.out.printf("%d --> %d; ", i, x.apply(i));
        }
        System.out.println();
    }
}
