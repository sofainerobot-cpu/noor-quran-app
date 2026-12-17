package com.example

import android.content.Context
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

/**
 * Regression guard: a plain <View> divider in the expanded countdown
 * layout (commit 7d784fe) is not a RemoteViews-supported class, so
 * SystemUI failed inflating the whole prayer notification and it
 * disappeared entirely on the user's phone, even after opening the app.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PrayerNotificationLayoutTest {

    // View classes Android allows inside RemoteViews.
    private val remoteViewsAllowed = setOf(
        "AnalogClock", "Button", "Chronometer", "FrameLayout", "GridView",
        "ImageButton", "ImageView", "LinearLayout", "ListView",
        "ProgressBar", "RadioButton", "RadioGroup", "RelativeLayout",
        "StackView", "TextView", "ViewFlipper", "AdapterViewFlipper",
        "ViewStub", "include"
    )

    private fun layoutTags(context: Context, layoutRes: Int): List<String> {
        val parser = context.resources.getLayout(layoutRes)
        val tags = mutableListOf<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) tags += parser.name
            event = parser.next()
        }
        return tags
    }

    @Test
    fun countdownLayouts_onlyUseRemoteViewsSupportedClasses() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (layout in listOf(
            R.layout.notification_prayer_countdown,
            R.layout.notification_prayer_countdown_collapsed
        )) {
            val unsupported = layoutTags(context, layout)
                .filter { it !in remoteViewsAllowed }
            assertTrue(
                "Layout $layout uses RemoteViews-unsupported classes: $unsupported",
                unsupported.isEmpty()
            )
        }
    }

    @Test
    fun countdownLayouts_inflateAsRemoteViews() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (layout in listOf(
            R.layout.notification_prayer_countdown,
            R.layout.notification_prayer_countdown_collapsed
        )) {
            val root = RemoteViews(context.packageName, layout).apply(context, null)
            assertTrue(root.findViewById<android.view.View>(
                R.id.prayer_countdown_title) != null)
            assertTrue(root.findViewById<android.view.View>(
                R.id.prayer_countdown_elapsed) != null)
        }
    }
}
