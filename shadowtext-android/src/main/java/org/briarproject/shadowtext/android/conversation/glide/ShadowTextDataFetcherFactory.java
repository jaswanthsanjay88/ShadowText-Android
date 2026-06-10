package org.briarproject.shadowtext.android.conversation.glide;

import org.briarproject.bramble.api.db.DatabaseExecutor;
import org.briarproject.shadowtext.api.attachment.AttachmentHeader;
import org.briarproject.shadowtext.api.attachment.AttachmentReader;
import org.briarproject.nullsafety.NotNullByDefault;

import java.util.concurrent.Executor;

import javax.inject.Inject;

@NotNullByDefault
public class ShadowTextDataFetcherFactory {

	private final AttachmentReader attachmentReader;
	@DatabaseExecutor
	private final Executor dbExecutor;

	@Inject
	public ShadowTextDataFetcherFactory(AttachmentReader attachmentReader,
			@DatabaseExecutor Executor dbExecutor) {
		this.attachmentReader = attachmentReader;
		this.dbExecutor = dbExecutor;
	}

	ShadowTextDataFetcher createShadowTextDataFetcher(AttachmentHeader model) {
		return new ShadowTextDataFetcher(attachmentReader, dbExecutor, model);
	}

}
