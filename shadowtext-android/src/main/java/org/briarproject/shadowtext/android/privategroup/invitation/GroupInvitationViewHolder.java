package org.briarproject.shadowtext.android.privategroup.invitation;

import android.view.View;

import org.briarproject.shadowtext.R;
import org.briarproject.shadowtext.android.sharing.InvitationAdapter.InvitationClickListener;
import org.briarproject.shadowtext.android.sharing.InvitationViewHolder;
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationItem;

import javax.annotation.Nullable;

import static org.briarproject.shadowtext.android.util.UiUtils.getContactDisplayName;

class GroupInvitationViewHolder
		extends InvitationViewHolder<GroupInvitationItem> {

	GroupInvitationViewHolder(View v) {
		super(v);
	}

	@Override
	public void onBind(@Nullable GroupInvitationItem item,
			InvitationClickListener<GroupInvitationItem> listener) {
		super.onBind(item, listener);
		if (item == null) return;

		sharedBy.setText(
				sharedBy.getContext().getString(R.string.groups_created_by,
						getContactDisplayName(item.getCreator())));
	}

}