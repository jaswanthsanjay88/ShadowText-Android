package org.briarproject.shadowtext.client;

import org.briarproject.shadowtext.api.client.MessageTracker;

import dagger.Module;
import dagger.Provides;

@Module
public class ShadowTextClientModule {

	@Provides
	MessageTracker provideMessageTracker(MessageTrackerImpl messageTracker) {
		return messageTracker;
	}
}
