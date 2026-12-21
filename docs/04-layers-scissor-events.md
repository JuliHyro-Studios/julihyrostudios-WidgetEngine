# 04 · Z-Layers, Scissor Clipping & Events

## Z-Layer Stack (`Geometry.Layer`)
`WidgetHost.render(...)` renders in three strict passes:
1. **`BASE` (`Z = 0`):** The root layout tree.
2. **`POPUP` (`Z = 250`):** Modal popups, pickers, and overlays pushed via `host.pushPopup(widget)`. Translating `Z = 250` ensures flat popup backgrounds always render cleanly **above** 3D Minecraft `ItemStack` models (`Z = 150`).
3. **`DRAG GHOST` (`Z = 400`) & `TOOLTIP`:** Active dragged item ghost and top-most tooltip text.

## Scissor Clipping Stack (`ScissorStack`)
`ctx.pushScissor(rect)` automatically **intersects** the new clip rectangle with the parent clip rectangle, preventing nested scroll views from bleeding outside their outer container.
In `NeoDrawContextPort`, `activeScissors` tracks depth so `GuiGraphics.disableScissor()` is never called on an empty stack (avoiding `Scissor stack underflow` crashes).

## Event Dispatching (`WidgetHost`)
- **Top-down reverse hit-test:** Popups are tested before `BASE`; children are tested from last-drawn (top) to first-drawn (bottom).
- **Consume semantics:** Returning `true` or calling `event.consume()` stops propagation immediately.
- **Capture phase:** Dragging a scrollbar thumb or slider continues delivering `MouseDragEvent` to the captured widget even when the cursor leaves its bounds.
- **Scroll forwarding:** `ContainerWidget` and `TabContainer` forward `MouseScrollEvent` to the hovered child/active tab.
- **Focus & Escape:** Clicking a `focusable` widget focuses it; pressing `Escape` (`GLFW_KEY_ESCAPE`) closes the top popup first before closing the screen.
