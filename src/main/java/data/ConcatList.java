package data;


import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A list made of two lists, placed sequentially.
 * Does not support modification, it is only a view of the lists contents.
 * Use {@link ArrayList#ArrayList(Collection)} to copy the contents into a new modifiable list if you need to modify it.
 */
public class ConcatList<T> extends AbstractList<T> {

    private final List<? extends T> list1;
    private final List<? extends T> list2;

    public ConcatList(List<? extends T> list1, List<? extends T> list2) {
        this.list1 = list1;
        this.list2 = list2;
    }

    @Override
    public T get(int i) {
        if (i < list1.size())
            return list1.get(i);
        return list2.get(i - list1.size());
    }

    @Override
    public int size() {
        return list1.size() + list2.size();
    }
}
