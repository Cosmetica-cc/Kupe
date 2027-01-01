/*
 * Copyright 2024, 2025 Cosmetica
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cc.cosmetica.kupe.impl;

import cc.cosmetica.kupe.api.Context;
import cc.cosmetica.kupe.api.Renderable;
import cc.cosmetica.kupe.api.ResourceKey;
import cc.cosmetica.kupe.api.Text;
import cc.cosmetica.kupe.api.gui.Component;
import cc.cosmetica.kupe.api.maths.Dimensions;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertTrue;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_1;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_2;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_3;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_4;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_5;

public class ComponentTreeDebugTest {
	@Test
	public void backAfterTheInspectedNodeIsReplacedDoesNotCrash() {
		TestComponent container = new TestComponent("container",
				new TestComponent("old branch", new TestComponent("old leaf")));
		ComponentTree tree = buildTree(new TestComponent("root", container));
		for (int depth = 0; depth < 3; depth++) {
			assertTrue(tree.keyDebug(GLFW_KEY_2));
		}

		container.children = List.of(new TestComponent("replacement"));
		tree.rebuildComponents(List.of(container));
		tree.resizeAll(CONTEXT);

		assertTrue(tree.keyDebug(GLFW_KEY_1));
		assertSelected(tree, "container");
	}

	@Test
	public void rebuildRecoversToTheNearestSurvivingParent() {
		TestComponent container = new TestComponent("container",
				new TestComponent("old branch", new TestComponent("old inner", new TestComponent("old leaf"))));
		ComponentTree tree = buildTree(new TestComponent("root", container));
		for (int depth = 0; depth < 4; depth++) {
			assertTrue(tree.keyDebug(GLFW_KEY_2));
		}
		assertSelected(tree, "old leaf");

		container.children = List.of(new TestComponent("replacement"));
		tree.rebuildComponents(List.of(container));
		tree.resizeAll(CONTEXT);

		assertSelected(tree, "replacement");
		assertTrue(tree.keyDebug(GLFW_KEY_1));
		assertSelected(tree, "container");
	}

	@Test
	public void fullRebuildResetsAnOutOfRangeChildIndex() {
		TestComponent root = new TestComponent("root", new TestComponent("first"), new TestComponent("second"));
		ComponentTree tree = buildTree(root);
		assertTrue(tree.keyDebug(GLFW_KEY_2));
		assertTrue(tree.keyDebug(GLFW_KEY_4));
		assertSelected(tree, "second");

		root.children = List.of(new TestComponent("remaining"));
		tree.rebuildAll();
		tree.resizeAll(CONTEXT);

		assertSelected(tree, "remaining");
	}

	@Test
	public void previousOnAnEmptyParentDoesNotLeaveANegativeIndex() {
		TestComponent root = new TestComponent("root");
		ComponentTree tree = buildTree(root);
		assertTrue(tree.keyDebug(GLFW_KEY_2));
		assertTrue(tree.keyDebug(GLFW_KEY_3));

		root.children = List.of(new TestComponent("new child"));
		tree.rebuildAll();
		tree.resizeAll(CONTEXT);

		assertSelected(tree, "new child");
	}

	private static ComponentTree buildTree(TestComponent root) {
		ComponentTree tree = new ComponentTree(root);
		tree.buildAll();
		tree.resizeAll(CONTEXT);
		return tree;
	}

	private static void assertSelected(ComponentTree tree, String componentName) {
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		PrintStream original = System.out;
		try (PrintStream capture = new PrintStream(output, true, StandardCharsets.UTF_8)) {
			System.setOut(capture);
			tree.keyDebug(GLFW_KEY_5);
		} finally {
			System.setOut(original);
		}
		String message = output.toString(StandardCharsets.UTF_8);
		assertTrue(message, message.lines().anyMatch(line -> line.equals("[Kupe Inspect] Component: " + componentName)));
	}

	private static final class TestComponent extends Component {
		private final String name;
		private List<Component> children;

		TestComponent(String name, Component... children) {
			this.name = name;
			this.children = List.of(children);
		}

		@Override
		public List<Component> build() {
			return this.children;
		}

		@Override
		public String toString() {
			return this.name;
		}
	}

	private static final Context CONTEXT = new Context() {
		@Override
		public int getWidth(Text text) { throw new UnsupportedOperationException(); }

		@Override
		public int getLineHeight() { throw new UnsupportedOperationException(); }

		@Override
		public int getTextHeight(Text text, int maxWidth) { throw new UnsupportedOperationException(); }

		@Override
		public AbstractTexture getTexture(ResourceKey location) { throw new UnsupportedOperationException(); }

		@Override
		public Optional<Dimensions> getImageDimensions(ResourceKey location) { throw new UnsupportedOperationException(); }

		@Override
		public List<Renderable> split(Text text, int maxWidth) { throw new UnsupportedOperationException(); }

		@Override
		public int getViewWidth() { return 320; }

		@Override
		public int getViewHeight() { return 240; }
	};
}
