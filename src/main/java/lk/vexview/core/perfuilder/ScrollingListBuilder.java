package lk.vexview.core.perfuilder;

import java.util.Arrays;
import java.util.List;
import lk.vexview.core.component.VexScrollingList;

public class ScrollingListBuilder {
    private final VexScrollingList component;

    public ScrollingListBuilder(String id, int x, int y, int width, int height) {
        this.component = new VexScrollingList(id, x, y, width, height);
    }

    public ScrollingListBuilder items(List<String> items) {
        this.component.setItems(items);
        return this;
    }

    public ScrollingListBuilder items(String ... stringArray) {
        this.component.setItems(Arrays.asList(stringArray));
        return this;
    }

    public ScrollingListBuilder scrollPosition(int scrollPosition) {
        this.component.setScrollPosition(scrollPosition);
        return this;
    }

    public ScrollingListBuilder visibleCount(int visibleCount) {
        this.component.setVisibleItemCount(visibleCount);
        return this;
    }

    public ScrollingListBuilder itemHeight(int itemHeight) {
        this.component.setItemHeight(itemHeight);
        return this;
    }

    public ScrollingListBuilder itemColor(String itemColor) {
        this.component.setItemColor(itemColor);
        return this;
    }

    public VexScrollingList build() {
        return this.component;
    }
}

