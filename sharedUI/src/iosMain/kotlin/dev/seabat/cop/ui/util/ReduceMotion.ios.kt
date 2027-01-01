package dev.seabat.cop.ui.util

import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

actual fun isReduceMotionEnabled(): Boolean = UIAccessibilityIsReduceMotionEnabled()
