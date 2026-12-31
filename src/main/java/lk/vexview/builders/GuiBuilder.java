package lk.vexview.builders;

import java.io.IOException;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import lk.vexview.gui.VexGui;
import lk.vexview.gui.VexInventoryGui;
import lk.vexview.gui.components.VexButton;
import lk.vexview.gui.components.VexComponents;
import lk.vexview.gui.components.VexEntityDraw;
import lk.vexview.gui.components.VexScrollingList;
import lk.vexview.gui.components.VexSlot;
import lk.vexview.gui.components.VexTextArea;
import lk.vexview.gui.components.VexTextField;
import lk.vexview.gui.components.expand.VexBase64Image;

public class GuiBuilder extends Locator {
    public Collection<VexComponents> components = new ConcurrentLinkedQueue<VexComponents>();
    public int rightOffset;
    public int bottomOffset;
    public int width;
    public int height;
    protected GuiBuilder parent;
    public boolean closable = true;

    protected GuiBuilder() {
    }

    public static GuiBuilder builder() {
        return new GuiBuilder();
    }

    public GuiBuilder size(int width, int height) {
        if (this.parent != null) {
            this.parent.size(width, height);
            return this;
        }
        this.width = width;
        this.height = height;
        return this;
    }

    public GuiBuilder border(int horizontal, int vertical) {
        this.rightOffset = horizontal;
        this.bottomOffset = vertical;
        return this;
    }

    static void measureComponents(Collection<?> components, AtomicInteger maxWidth, AtomicInteger maxHeight) {
        for (Object item : components) {
            if (!(item instanceof VexComponents component)) continue;

            int width;
            int height;
            if (item instanceof lk.vexview.gui.components.VexText text) {
                AtomicInteger textWidth = new AtomicInteger();
                AtomicInteger textHeight = new AtomicInteger();
                MinecraftFontSizeCalculation.calculatedSize(textWidth, textHeight, text.getText());
                width = (int) Math.abs(text.getScale() * textWidth.get());
                height = (int) Math.abs(text.getScale() * textHeight.get());
            } else if (item instanceof lk.vexview.gui.components.VexImage image) {
                width = Math.max(image.getW(), image.getXs());
                height = Math.max(image.getH(), image.getYs());
            } else if (item instanceof VexButton button) {
                width = button.getW();
                height = button.getH();
            } else if (item instanceof VexBase64Image image) {
                width = image.getW();
                height = image.getH();
            } else if (item instanceof VexEntityDraw entity) {
                width = entity.getScale() / 2;
                height = 0;
            } else if (item instanceof VexSlot || item instanceof VexScrollingList
                    || item instanceof VexTextField || item instanceof VexTextArea) {
                width = component.getWidth();
                height = component.getHeight();
            } else {
                continue;
            }
            maxWidth.set(Math.max(maxWidth.get(), component.getX() + width));
            maxHeight.set(Math.max(maxHeight.get(), component.getY() + height));
        }
    }

    public GuiBuilder calculateSize() {
        if (this.parent != null) {
            this.parent.calculateSize();
            return this;
        }
        AtomicInteger maxWidth = new AtomicInteger();
        AtomicInteger maxHeight = new AtomicInteger();
        GuiBuilder.measureComponents(this.components, maxWidth, maxHeight);
        this.width = maxWidth.get() + this.rightOffset;
        this.height = maxHeight.get() + this.bottomOffset;
        return this;
    }

    public GuiBuilder newContext() {
        GuiBuilder guiBuilder = new GuiBuilder();
        guiBuilder.components = this.components;
        guiBuilder.width = this.width;
        guiBuilder.height = this.height;
        guiBuilder.rightOffset = this.rightOffset;
        guiBuilder.bottomOffset = this.bottomOffset;
        guiBuilder.closable = this.closable;
        guiBuilder.parent = this;
        return guiBuilder;
    }

    public GuiBuilder newContext(Consumer<GuiBuilder> consumer) {
        this.newContext().accept(consumer);
        return this;
    }

    public GuiBuilder accept(Consumer<? super GuiBuilder> consumer) {
        consumer.accept(this);
        return this;
    }

    public GuiBuilder image(Function<ImageBuilder, ImageBuilder> function) {
        ImageBuilder imageBuilder = function.apply(ImageBuilder.builder().location(this.xOffset, this.yOffset));
        if (imageBuilder instanceof Base64ImageBuilder) {
            Base64ImageBuilder base64ImageBuilder = (Base64ImageBuilder)imageBuilder;
            try {
                return this.addComponent(base64ImageBuilder.image());
            }
            catch (IOException ioException) {
                throw new IllegalStateException("无法构建 Base64 图片", ioException);
            }
        }
        return this.addComponent(imageBuilder.build());
    }

    public GuiBuilder scrollingList(Function<ScrollingListBuilder, ScrollingListBuilder> function) {
        return this.addComponent(function.apply(ScrollingListBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public GuiBuilder input(Function<InputFieldBuilder, InputFieldBuilder> function) {
        return this.addComponent(function.apply(InputFieldBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public GuiBuilder text(Function<TextBuilder, TextBuilder> function) {
        return this.addComponent(function.apply(TextBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public GuiBuilder check(Function<CheckboxBuilder, CheckboxBuilder> function) {
        return this.addComponent(function.apply(CheckboxBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public GuiBuilder button(Function<ButtonBuilder, ButtonBuilder> function) {
        return this.addComponent(function.apply(ButtonBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public GuiBuilder draw(Function<EntityDrawBuilder<?>, EntityDrawBuilder<?>> function) {
        return this.addComponent(function.apply((EntityDrawBuilder<?>)EntityDrawBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    public GuiBuilder slot(Function<SlotBuilder, SlotBuilder> function) {
        return this.addComponent(function.apply(SlotBuilder.builder().location(this.xOffset, this.yOffset)).build());
    }

    @Override
    public GuiBuilder offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    @Override
    public GuiBuilder location(int x, int y) {
        super.location(x, y);
        return this;
    }

    public GuiBuilder addComponent(VexComponents vexComponents) {
        this.components.add(Objects.requireNonNull(vexComponents, "Component cannot be null"));
        return this;
    }

    public Collection<VexComponents> getComponents() {
        return this.components;
    }

    public GuiBuilder setComponents(Collection<VexComponents> collection) {
        this.components = Objects.requireNonNull(collection, "Components cannot be null.");
        return this;
    }

    public GuiBuilder closable(boolean closable) {
        if (this.parent != null) {
            this.parent.closable(closable);
        } else {
            this.closable = closable;
        }
        return this;
    }

    public VexGui build(String url, int x, int y) {
        if (this.parent != null) {
            return this.parent.build(url, x, y);
        }
        this.componentErrorDetection();
        VexGui vexGui = new VexGui(url, x, y, this.width, this.height, ReflectionUtil.wrappedList(this.components));
        vexGui.setClosable(this.closable);
        return vexGui;
    }

    public GuiBuilder componentErrorDetection() {
        int slotIndex = 0;
        for (VexComponents vexComponents : this.components) {
            if (vexComponents instanceof VexSlot slot) slot.setId(slotIndex++);
        }
        return this;
    }

    public synchronized VexGui buildWith(Slice9 slice9, int x, int y) {
        if (this.parent != null) {
            return this.parent.buildWith(slice9, x, y);
        }
        Slice9 sliceCopy = slice9.clone();
        sliceCopy.size(this.width, this.height);
        sliceCopy.location(0, 0);
        this.location(0, 0);
        Collection<VexComponents> collection = this.components;
        this.components = new ConcurrentLinkedQueue<VexComponents>();
        sliceCopy.accept(this, false);
        this.components.addAll(collection);
        collection.clear();
        collection.addAll(this.components);
        this.components = collection;
        return this.build(slice9.center, x, y);
    }

    public VexInventoryGui buildInventory(String url, int x, int y, int width, int height, int slotLeft, int slotTop) {
        if (this.parent != null) {
            return this.parent.buildInventory(url, x, y, width, height, slotLeft, slotTop);
        }
        this.componentErrorDetection();
        VexInventoryGui vexInventoryGui = new VexInventoryGui(url, x, y, width, height, this.width, this.height, slotLeft, slotTop);
        vexInventoryGui.setComponents(ReflectionUtil.wrappedList(this.components));
        vexInventoryGui.setClosable(this.closable);
        return vexInventoryGui;
    }

    @Override
    public GuiBuilder copy(Locator locator) {
        GuiBuilder guiBuilder = new GuiBuilder();
        this.copyLocationTo(guiBuilder, locator);
        guiBuilder.components = this.components;
        guiBuilder.width = this.width;
        guiBuilder.height = this.height;
        guiBuilder.rightOffset = this.rightOffset;
        guiBuilder.bottomOffset = this.bottomOffset;
        guiBuilder.closable = this.closable;
        guiBuilder.parent = this.parent;
        return guiBuilder;
    }

    public static GuiBuilder of(VexGui vexGui) {
        GuiBuilder guiBuilder = new GuiBuilder();
        guiBuilder.components = vexGui.getComponents();
        guiBuilder.closable = vexGui.isClosable();
        guiBuilder.height = vexGui.getHeight();
        guiBuilder.width = vexGui.getWidth();
        return guiBuilder;
    }
}
