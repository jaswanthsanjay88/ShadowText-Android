package org.briarproject.shadowtext.android.conversation.glide;


import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.signature.ObjectKey;

import org.briarproject.shadowtext.android.ShadowTextApplication;
import org.briarproject.shadowtext.api.attachment.AttachmentHeader;
import org.briarproject.nullsafety.MethodsNotNullByDefault;
import org.briarproject.nullsafety.ParametersNotNullByDefault;

import java.io.InputStream;

import javax.inject.Inject;

@MethodsNotNullByDefault
@ParametersNotNullByDefault
public final class ShadowTextModelLoader
		implements ModelLoader<AttachmentHeader, InputStream> {

	@Inject
	ShadowTextDataFetcherFactory dataFetcherFactory;

	ShadowTextModelLoader(ShadowTextApplication app) {
		app.getApplicationComponent().inject(this);
	}

	@Override
	public LoadData<InputStream> buildLoadData(AttachmentHeader model,
			int width, int height, Options options) {
		ObjectKey key = new ObjectKey(model.getMessageId());
		ShadowTextDataFetcher dataFetcher =
				dataFetcherFactory.createShadowTextDataFetcher(model);
		return new LoadData<>(key, dataFetcher);
	}

	@Override
	public boolean handles(AttachmentHeader model) {
		return true;
	}
}
