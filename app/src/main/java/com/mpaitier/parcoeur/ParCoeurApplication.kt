package com.mpaitier.parcoeur

import android.app.Application
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import com.mpaitier.parcoeur.core.di.AppContainer
import com.mpaitier.parcoeur.core.notifications.ReminderNotifications
import com.mpaitier.parcoeur.core.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Also gives Coil its image loader, the one every image of the app goes through
class ParCoeurApplication :
    Application(),
    SingletonImageLoader.Factory {
    // Lives as long as the app process
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
        ReminderNotifications.createChannel(this)

        // Every change of a deadline, a course or a chapter plans the reminders again
        val scheduler = ReminderScheduler(this)
        applicationScope.launch {
            AppContainer.getUpcomingRemindersUseCase()().collect { scheduler.sync(it) }
        }
    }

    // Animated GIFs play: with the decoder of the system from Android 9, with
    // Coil's own before. The network part (OkHttp) is added by Coil itself.
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(AnimatedImageDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .build()
}
