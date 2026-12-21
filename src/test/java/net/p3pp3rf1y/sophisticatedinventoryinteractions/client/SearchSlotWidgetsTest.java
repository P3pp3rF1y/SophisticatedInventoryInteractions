package net.p3pp3rf1y.sophisticatedinventoryinteractions.client;

import net.minecraft.SharedConstants;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockMakers;
import org.mockito.MockedStatic;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

class SearchSlotWidgetsTest {
	private static final int LEFT = 40;
	private static final int TOP = 30;
	private static final FocusNavigationEvent.TabNavigation TAB = new FocusNavigationEvent.TabNavigation(true);
	private static Minecraft minecraft;
	private MockedStatic<Minecraft> minecraftInstance;

	@BeforeAll
	static void setup() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		minecraft = mock(Minecraft.class, withSettings().mockMaker(MockMakers.SUBCLASS));
	}

	@BeforeEach
	void initializeMouseInput() {
		minecraftInstance = mockStatic(Minecraft.class);
		minecraftInstance.when(Minecraft::getInstance).thenReturn(minecraft);
		when(minecraft.getLastInputType()).thenReturn(InputType.MOUSE);
	}

	@AfterEach
	void restoreMinecraftInstance() {
		minecraftInstance.close();
	}

	@Test
	void syncExcludesFilteredFocusedSlotWithoutDisablingTheMenuSlot() {
		SearchSlotWidgets search = new SearchSlotWidgets();
		SlotWidget widget = makeWidget(0);
		SlotGroup group = group(widget);
		FocusRoot screen = new FocusRoot(group);
		screen.nextFocusPath(TAB).applyFocus(true);
		widget.slot().x = SearchSlotWidgets.HIDDEN_SLOT_X;
		search.sync(screen, Set.of(0), LEFT, TOP, true, true);

		assertFalse(widget.isVisible());
		assertFalse(widget.isActive());
		assertFalse(widget.isFocused());
		assertFalse(widget.isMouseOver(widget.getX() + 1, widget.getY() + 1));
		assertTrue(widget.slot().isActive());
		assertNull(group.getFocused());
		assertNull(screen.getCurrentFocusPath());
		assertNull(screen.nextFocusPath(TAB));
	}

	@Test
	void syncRestoresAFilteredSlotWhenItBecomesVisibleAgain() {
		SearchSlotWidgets search = new SearchSlotWidgets();
		SlotWidget widget = makeWidget(0, SearchSlotWidgets.HIDDEN_SLOT_X);
		SlotGroup group = group(widget);
		FocusRoot screen = new FocusRoot(group);
		search.sync(screen, Set.of(0), LEFT, TOP, false, true);

		widget.slot().x = 8;
		widget.slot().y = 23;
		search.sync(screen, Set.of(0), LEFT, TOP, true, false);

		assertEquals(LEFT + 7, widget.getX());
		assertEquals(TOP + 22, widget.getY());
		assertTrue(widget.isVisible());
		assertTrue(widget.isMouseOver(widget.getX() + 1, widget.getY() + 1));
		assertNull(screen.getCurrentFocusPath());
		screen.nextFocusPath(TAB).applyFocus(true);
		assertSame(widget, group.getFocused());
	}

	@Test
	void syncHidesRebuiltFilteredWidgetsWithoutMovingSlots() {
		SearchSlotWidgets search = new SearchSlotWidgets();
		SlotWidget rebuilt = makeWidget(0, SearchSlotWidgets.HIDDEN_SLOT_X);
		FocusRoot screen = new FocusRoot(group(rebuilt));

		search.sync(screen, Set.of(0), LEFT, TOP, false, true);

		assertFalse(rebuilt.isVisible());
		assertEquals(SearchSlotWidgets.HIDDEN_SLOT_X, rebuilt.slot().x);
	}

	@Test
	void syncPreservesFocusOnAnUnfilteredWidget() {
		SearchSlotWidgets search = new SearchSlotWidgets();
		SlotWidget unfiltered = makeWidget(2);
		SlotGroup unfilteredGroup = group(unfiltered);
		FocusRoot screen = new FocusRoot(unfilteredGroup);
		screen.nextFocusPath(TAB).applyFocus(true);

		SlotWidget rebuilt = makeWidget(0, SearchSlotWidgets.HIDDEN_SLOT_X);
		screen.groups = List.of(group(rebuilt), unfilteredGroup);

		search.sync(screen, Set.of(0), LEFT, TOP, false, true);

		assertSame(unfilteredGroup, screen.getFocused());
		assertSame(unfiltered, unfilteredGroup.getFocused());
	}

	@Test
	void syncDoesNotShowAWidgetThatWasHiddenIndependently() {
		SearchSlotWidgets search = new SearchSlotWidgets();
		SlotWidget widget = makeWidget(1, SearchSlotWidgets.HIDDEN_SLOT_X);
		widget.setVisible(false);
		FocusRoot screen = new FocusRoot(group(widget));
		search.sync(screen, Set.of(1), LEFT, TOP, false, true);

		widget.slot().x = 8;
		search.sync(screen, Set.of(0, 1), LEFT, TOP, true, false);

		assertFalse(widget.isVisible());
	}

	private static SlotWidget makeWidget(int index) {
		return makeWidget(index, 8);
	}

	private static SlotWidget makeWidget(int index, int x) {
		Slot slot = new Slot(new SimpleContainer(1), 0, x, 12, Slot.Section.CONTAINER);
		slot.index = index;
		return new SlotWidget(slot, minecraft, 176, LEFT, TOP, SlotWidget.defaultTooltip(minecraft));
	}

	private static SlotGroup group(SlotWidget... widgets) {
		return new SlotGroup(Component.empty(), List.of(widgets));
	}

	private static class FocusRoot extends AbstractContainerEventHandler {
		private List<SlotGroup> groups;

		private FocusRoot(SlotGroup group) {
			groups = List.of(group);
		}

		@Override
		public List<SlotGroup> children() {
			return groups;
		}
	}
}
