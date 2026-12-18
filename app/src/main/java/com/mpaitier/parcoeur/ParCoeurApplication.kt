package com.mpaitier.parcoeur

import android.app.Application
import android.os.Build
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.intercept.Interceptor
import coil3.network.httpHeaders
import coil3.request.ImageResult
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
    // Every image is asked for with the app's own User-Agent: some sites, like
    // Wikimedia (Wikipedia, Commons), refuse the default one of OkHttp (403).
    override fun newImageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components {
            add(AppUserAgent)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(AnimatedImageDecoder.Factory())
            } else {
                add(GifDecoder.Factory())
            }
        }
        .build()
}

// Puts the app's User-Agent on every image request: name, version and a way to
// reach the author, as Wikimedia's User-Agent policy asks
private object AppUserAgent : Interceptor {
    private const val HEADER = "User-Agent"
    private const val VALUE =
        "ParCoeur/${BuildConfig.VERSION_NAME} (https://github.com/mpaitier/par_coeur; mpaitier.apps@gmail.com)"

    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val headers = chain.request.httpHeaders.newBuilder().set(HEADER, VALUE).build()
        return chain.withRequest(chain.request.newBuilder().httpHeaders(headers).build()).proceed()
    }
}
