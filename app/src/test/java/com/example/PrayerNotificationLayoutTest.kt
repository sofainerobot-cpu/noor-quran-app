package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import com.example.prayer.PrayerAlarmStore
import com.example.prayer.PrayerCountdownNotification
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.robolectric.Shadows.shadowOf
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

    @Test
    fun appOpenRestore_postsCountdownNotification() {
        // The exact path that failed on the user's phone: opening the
        // app calls restoreAll() -> refreshCountdown() -> show().
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context as Application)
            .grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        context.getSharedPreferences("adhan_prefs", Context.MODE_PRIVATE).edit()
            .putBoolean("countdown_notification_enabled", true)
            .putBoolean("is_arabic_ui", true)
            .putString("time_fajr", "05:30")
            .putString("time_sunrise", "06:50")
            .putString("time_dhuhr", "12:45")
            .putString("time_asr", "15:30")
            .putString("time_maghrib", "18:10")
            .putString("time_isha", "19:40")
            .putString("city_label", "بغلية / Baghlia")
            .commit()

        PrayerAlarmStore.restoreAll(context)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        val posted = shadowOf(manager)
            .getNotification(PrayerCountdownNotification.NOTIFICATION_ID)
        assertNotNull("Prayer countdown notification was not posted", posted)
        // Both custom views must inflate (this is what SystemUI does;
        // failure here is what made the notification disappear).
        assertNotNull(posted.contentView?.apply(context, null))
        assertNotNull(posted.bigContentView?.apply(context, null))
    }
}
