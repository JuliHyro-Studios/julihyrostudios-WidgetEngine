package org.julihyro.studios.widgetengine.internal.neoforge;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.julihyro.studios.widgetengine.api.Theme;
import org.julihyro.studios.widgetengine.api.WidgetHost;

public abstract class WidgetEngineScreen extends Screen {
    protected final WidgetHost host;

    protected WidgetEngineScreen(Component title) {
        this(title, Theme.julihyroDark());
    }

    protected WidgetEngineScreen(Component title, Theme theme) {
        super(title);
        this.host = new WidgetHost(theme);
    }

    @Override
    protected void init() {
        super.init();
        host.resize(this.width, this.height);
        buildUi(host);
        host.relayout();
    }

    protected abstract void buildUi(WidgetHost host);

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        NeoDrawContextPort ctx = new NeoDrawContextPort(graphics, this.font);
        host.render(ctx, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return host.dispatchMouseClick(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return host.dispatchMouseDrag(mouseX, mouseY, dragX, dragY, button) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return host.dispatchMouseRelease(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return host.dispatchMouseScroll(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (host.dispatchKeyPress(keyCode, scanCode, modifiers)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (host.dispatchCharType(codePoint, modifiers)) {
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
