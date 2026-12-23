package com.example.firefly

import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder

// Android starts this class when you choose the wallpaper
class FireflyWallpaper : WallpaperService() {
    override fun onCreateEngine(): Engine = FireflyEngine()

    // The engine does the actual work
    inner class FireflyEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var x = 300f
        private var y = 600f
        private var visible = false

        private val frame = Runnable { draw() }

        private fun draw() {
            val canvas = surfaceHolder.lockCanvas() ?: return
            canvas.drawColor(Color.rgb(7, 25, 31))      // dark pond
            paint.color = Color.rgb(222, 240, 120)      // firefly glow
            canvas.drawCircle(x, y, 20f, paint)
            surfaceHolder.unlockCanvasAndPost(canvas)
            handler.removeCallbacks(frame)
            if (visible) handler.postDelayed(frame, 33) // about 30 per second
        }

        // Ask Android to send us your touches
        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
        }

        // Stop drawing when hidden, to save battery
        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            if (visible) draw() else handler.removeCallbacks(frame)
        }

        // The dot jumps to your finger
        override fun onTouchEvent(event: MotionEvent) {
            x = event.x
            y = event.y
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(frame)
            super.onSurfaceDestroyed(holder)
        }
    }
}
