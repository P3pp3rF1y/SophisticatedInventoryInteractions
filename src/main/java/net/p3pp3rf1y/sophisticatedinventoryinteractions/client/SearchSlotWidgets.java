package net.p3pp3rf1y.sophisticatedinventoryinteractions.client;

import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

final class SearchSlotWidgets {
	static final int HIDDEN_SLOT_X = -2000;

	private final Set<SlotWidget> hiddenWidgets = Collections.newSetFromMap(new WeakHashMap<>());

	void sync(ContainerEventHandler screen, Set<Integer> filteredSlotIndexes, int leftPos, int topPos, boolean positionsChanged, boolean filtering) {
		if (!filtering) {
			hiddenWidgets.forEach(widget -> widget.setVisible(true));
			hiddenWidgets.clear();
			if (!positionsChanged) {
				return;
			}
		}

		for (GuiEventListener child : screen.children()) {
			if (!(child instanceof SlotGroup group)) {
				continue;
			}
			boolean updateGroupPosition = false;
			for (SlotWidget widget : group.children()) {
				if (!filteredSlotIndexes.contains(widget.slot().index)) {
					continue;
				}
				if (filtering) {
					updateVisibility(screen, group, widget);
				}
				if (positionsChanged) {
					widget.setY(topPos + widget.slot().y - 1);
					updateGroupPosition = true;
				}
			}
			if (updateGroupPosition) {
				group.updateX(leftPos);
			}
		}
	}

	private void updateVisibility(ContainerEventHandler screen, SlotGroup group, SlotWidget widget) {
		if (widget.slot().x != HIDDEN_SLOT_X) {
			if (hiddenWidgets.remove(widget)) {
				widget.setVisible(true);
			}
			return;
		}

		if (group.getFocused() == widget) {
			if (screen.getFocused() == group) {
				screen.setFocused(null);
			} else {
				group.setFocused(null);
			}
		}
		if (widget.isVisible()) {
			widget.setVisible(false);
			hiddenWidgets.add(widget);
		}
	}
}
