package dev.seabat.cop.ui.util

import android.animation.ValueAnimator

// 「アニメーションを無効化」などで、アニメーションの長さが0になっているときに false を返す
actual fun isReduceMotionEnabled(): Boolean = !ValueAnimator.areAnimatorsEnabled()
