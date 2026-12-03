package com.example.moa

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.svg.SvgDecoder
import com.example.moa.core.di.AppContainer
import com.example.moa.core.push.PushNotifications

class MoaApplication : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
        PushNotifications.createChannel(this)
    }

    /** Global Coil loader with SVG support for the design illustrations. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
}
