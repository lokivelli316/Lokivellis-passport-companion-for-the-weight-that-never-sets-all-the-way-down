package com.lokivelli.passport;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.webkit.WebView;

/** A web view that keeps what is typed away from autofill services and out of the keyboard's memory. */
final class PageView extends WebView {
    PageView(Context c) {
        super(c);
        setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
        if (android.os.Build.VERSION.SDK_INT >= 30) setImportantForContentCapture(View.IMPORTANT_FOR_CONTENT_CAPTURE_NO_EXCLUDE_DESCENDANTS);
    }

    @Override public InputConnection onCreateInputConnection(EditorInfo info) {
        InputConnection c = super.onCreateInputConnection(info);
        info.imeOptions |= EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        return c;
    }
}
