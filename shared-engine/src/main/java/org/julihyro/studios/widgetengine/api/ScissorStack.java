package org.julihyro.studios.widgetengine.api;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public final class ScissorStack {
    private final Deque<Geometry.Rect> stack = new ArrayDeque<>();

    public Geometry.Rect push(Geometry.Rect rect) {
        Geometry.Rect effective = stack.isEmpty() ? rect : stack.peek().intersect(rect);
        stack.push(effective);
        return effective;
    }

    public Optional<Geometry.Rect> pop() {
        if (!stack.isEmpty()) {
            stack.pop();
        }
        return Optional.ofNullable(stack.peek());
    }

    public Optional<Geometry.Rect> peek() {
        return Optional.ofNullable(stack.peek());
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }

    public void clear() {
        stack.clear();
    }
}
