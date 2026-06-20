package com.zajfert.pomodoro.domain.usecase

import javax.inject.Inject

class FormatTimeUseCase @Inject constructor() {
    operator fun invoke(seconds: Long): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }
}
