package org.briarproject.shadowtext.android.conversation;

import org.briarproject.shadowtext.android.view.ShadowTextRecyclerViewScrollListener;
import org.briarproject.nullsafety.NotNullByDefault;

@NotNullByDefault
class ConversationScrollListener extends
		ShadowTextRecyclerViewScrollListener<ConversationAdapter, ConversationItem> {

	private final ConversationViewModel viewModel;

	protected ConversationScrollListener(ConversationAdapter adapter,
			ConversationViewModel viewModel) {
		super(adapter);
		this.viewModel = viewModel;
	}

	@Override
	protected void onItemVisible(ConversationItem item) {
		if (!item.isRead()) {
			viewModel.markMessageRead(item.getGroupId(), item.getId());
			item.markRead();
		}
	}

}
