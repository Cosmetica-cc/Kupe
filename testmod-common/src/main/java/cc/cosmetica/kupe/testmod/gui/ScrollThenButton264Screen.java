/*
 * Kupe Testmod - Test and Example code for usage of the Kupe Library.
 * Written in 2024-2025 by Cosmetica Contributors
 * To the extent possible under law, the author(s) have dedicated all copyright and related and neighboring rights to this software to the public domain worldwide. This software is distributed without any warranty.
 * You should have received a copy of the CC0 Public Domain Dedication along with this software. If not, see <http://creativecommons.org/publicdomain/zero/1.0/>.
 */

package cc.cosmetica.kupe.testmod.gui;

import cc.cosmetica.kupe.api.ResourceKey;
import cc.cosmetica.kupe.api.Screen;
import cc.cosmetica.kupe.api.Screens;
import cc.cosmetica.kupe.api.Text;
import cc.cosmetica.kupe.api.gui.AbstractScrollContainer;
import cc.cosmetica.kupe.api.gui.Button;
import cc.cosmetica.kupe.api.gui.Component;
import cc.cosmetica.kupe.api.gui.Div;
import cc.cosmetica.kupe.api.gui.style.Style;
import cc.cosmetica.kupe.api.gui.style.Stylesheet;
import cc.cosmetica.kupe.api.maths.Margins;
import org.jetbrains.annotations.NotNull;

import static cc.cosmetica.kupe.api.gui.style.CommonProperties.*;

/**
 * Test scrolling div followed by button.
 * Added 26.4+ test to debug a rendering issue.
 */
public class ScrollThenButton264Screen extends Screen {
    public ScrollThenButton264Screen() {
        super(ID);
    }

    @Override
    protected Component[] buildScreen() {
        return new Component[]{
                new Div(
                        new Button(Text.literal("State Test"), () -> Screens.setScreen(StateTestScreen.ID)),
                        new Button(Text.literal("Fake Player Test"), () -> Screens.setScreen(FakePlayerTestScreen.ID)),
                        new Button(Text.literal("Resizing Edge Case"), () -> Screens.setScreen(OversizeAndMaxHeightTestCase.ID)),
                        new Button(Text.literal("Z Layering Test"), () -> Screens.setScreen(ZLayeringTest.ID)),
                        new Button(Text.literal("Does nothing"), () -> {}),
                        new Button(Text.GUI_DONE, Screens::closeCurrentScreen)
                ).tag("inner"),
                new Button(Text.GUI_CANCEL, Screens::closeCurrentScreen)
        };
    }

    @Override
    public @NotNull Stylesheet getStylesheet() {
        return super.getStylesheet()
                .tag("inner", Style.create()
                        .set(MIN_HEIGHT, fixedSize(0))
                        .set(MARGINS, fixed(new Margins(12, 0, 0, 0)))
                        .set(HEIGHT, fixedSize(60))
                        .set(Div.SCROLLBAR_POSITION, AbstractScrollContainer.ScrollbarPosition.OUTSIDE))
                .component(Button.class, Style.create()
                        .set(FLEX_SHRINK, 0));
    }

    public static final ResourceKey ID = new ResourceKey("kupe_test", "scroll_then_button");
}
