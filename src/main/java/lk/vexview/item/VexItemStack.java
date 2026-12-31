package lk.vexview.item;

import org.bukkit.inventory.ItemStack;

public class VexItemStack {
    private ItemStack itemStack;

    private VexItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public static VexItemStack of(ItemStack itemStack) {
        return new VexItemStack(itemStack);
    }

    public VexItemStack previewItem() {
        try {
            this.itemStack = ItemSerializer.putNbt(this.itemStack, "preview", "true");
        }
        catch (Exception exception) {
            Exception reflectionFailure = exception;
            exception.printStackTrace();
        }
        return this;
    }

    public VexItemStack setBack(String back) {
        if (!((String)back).contains("[local]")) {
            throw new IllegalArgumentException("背景必须是本地贴图！");
        }
        try {
            this.itemStack = ItemSerializer.putNbt(this.itemStack, "backimage", (String)back);
        }
        catch (Exception exception) {
            exception.printStackTrace();
        }
        return this;
    }

    public VexItemStack setHeight(int height) {
        try {
            this.itemStack = ItemSerializer.putNbt(this.itemStack, "showheight", "" + height);
        }
        catch (Exception exception) {
            Exception reflectionFailure = exception;
            exception.printStackTrace();
        }
        return this;
    }

    public ItemStack build() {
        return this.itemStack;
    }
}
