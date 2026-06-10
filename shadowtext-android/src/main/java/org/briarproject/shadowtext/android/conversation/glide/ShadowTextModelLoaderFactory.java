package org.briarproject.shadowtext.android.conversation.glide;

import com.bumptech.glide.load.model.ModelLoader;
import com.bumptech.glide.load.model.ModelLoaderFactory;
import com.bumptech.glide.load.model.MultiModelLoaderFactory;

import org.briarproject.shadowtext.android.ShadowTextApplication;
import org.briarproject.shadowtext.api.attachment.AttachmentHeader;
import org.briarproject.nullsafety.NotNullByDefault;

import java.io.InputStream;

@NotNullByDefault
class ShadowTextModelLoaderFactory
		implements ModelLoaderFactory<AttachmentHeader, InputStream> {

	private final ShadowTextApplication app;

	ShadowTextModelLoaderFactory(ShadowTextApplication app) {
		this.app = app;
	}

	@Override
	public ModelLoader<AttachmentHeader, InputStream> build(
			MultiModelLoaderFactory multiFactory) {
		return new ShadowTextModelLoader(app);
	}

	@Override
	public void teardown() {
		// noop
	}

}
