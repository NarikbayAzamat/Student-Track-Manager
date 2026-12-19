package com.example.studenttaskmanager.domain.usecase

import com.example.studenttaskmanager.domain.repository.AuthRepository
import com.example.studenttaskmanager.domain.repository.ReminderScheduler

// Sign out and remove this user's planned reminders from the phone
class SignOutUseCase(
    private val authRepository: AuthRepository,
    private val reminderScheduler: ReminderScheduler
) {
    operator fun invoke() {
        reminderScheduler.cancelAll()
        authRepository.signOut()
    }
}
