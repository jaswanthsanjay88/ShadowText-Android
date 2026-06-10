package org.briarproject.shadowtext.android.conversation.glide;

import android.graphics.Bitmap;

import com.bumptech.glide.load.MultiTransformation;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;

public class ShadowTextImageTransformation extends MultiTransformation<Bitmap> {

	public ShadowTextImageTransformation(Radii r) {
		super(new CenterCrop(), new CustomCornersTransformation(r));
	}

}
