import FirebaseCore
import FirebaseCrashlytics
import NSExceptionKtCrashlytics
import SwiftUI
import sharedUI

@main
struct iOSApp: App {
    init() {
        // Koin の初期化で落ちても記録できるよう、Crashlytics を先に有効にする
        FirebaseApp.configure()
        // 捕まらなかった Kotlin の例外を、発生場所つきで記録する
        NSExceptionKt.addReporter(.crashlytics(causedByStrategy: .append))

        KoinHelperKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
