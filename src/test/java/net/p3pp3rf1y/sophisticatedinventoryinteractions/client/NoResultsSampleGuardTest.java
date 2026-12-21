package net.p3pp3rf1y.sophisticatedinventoryinteractions.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoResultsSampleGuardTest {
	@Test
	void onlyCurrentVisibleLabelAcceptsCompletedReadback() {
		Object state = new Object();
		assertTrue(ScreenInteractionInjector.acceptsNoResultsSample(state, state, 4, 4, true));
		assertFalse(ScreenInteractionInjector.acceptsNoResultsSample(state, new Object(), 4, 4, true));
		assertFalse(ScreenInteractionInjector.acceptsNoResultsSample(state, null, 4, 4, true));
		assertFalse(ScreenInteractionInjector.acceptsNoResultsSample(state, state, 4, 5, true));
		assertFalse(ScreenInteractionInjector.acceptsNoResultsSample(state, state, 4, 4, false));
	}
}
