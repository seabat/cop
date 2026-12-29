package dev.seabat.cop.domain.model

/** 非同期処理の状態 */
sealed class RunStatus<T>(
    val data: T? = null,
    val message: String? = null
) {
    class Idle<T> : RunStatus<T>()

    class Success<T>(
        data: T
    ) : RunStatus<T>(data = data)

    class Error<T>(
        errorMessage: String
    ) : RunStatus<T>(message = errorMessage)

    class Loading<T> : RunStatus<T>()
}
