package org.briarproject.shadowtext.android.conversation;

import org.briarproject.shadowtext.android.activity.ActivityScope;
import org.briarproject.shadowtext.android.conversation.glide.ShadowTextDataFetcherFactory;

import dagger.Module;
import dagger.Provides;

@Module
public class ConversationModule {

	@ActivityScope
	@Provides
	ShadowTextDataFetcherFactory provideShadowTextDataFetcherFactory(
			ShadowTextDataFetcherFactory dataFetcherFactory) {
		return dataFetcherFactory;
	}

}
