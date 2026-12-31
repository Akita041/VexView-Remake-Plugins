package lk.vexview.builders;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ReflectionUtil {
    private ReflectionUtil() {
    }

    public static <T> List<T> wrappedList(Collection<T> collection) {
        if (collection instanceof List) {
            return (List<T>)collection;
        }
        return new ArrayList<>(collection);
    }
}
