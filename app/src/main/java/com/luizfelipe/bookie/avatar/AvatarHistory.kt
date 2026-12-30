package com.luizfelipe.bookie.avatar

import com.luizfelipe.bookie.data.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Aplica as mudanças da bonequinha ao perfil e lembra as anteriores, para desfazer. */
class AvatarHistory {
    private val _steps = MutableStateFlow<List<Map<String, String>>>(emptyList())
    val steps = _steps.asStateFlow()

    fun edit(profile: Profile, transform: (Avatar) -> Avatar): Profile {
        val changed = transform(Avatar(profile.avatar)).values
        if (changed == profile.avatar) return profile
        _steps.value = (_steps.value + profile.avatar).takeLast(LIMIT)
        return profile.copy(avatar = changed)
    }

    fun undo(profile: Profile): Profile {
        val previous = _steps.value.lastOrNull() ?: return profile
        _steps.value = _steps.value.dropLast(1)
        return profile.copy(avatar = previous)
    }

    private companion object {
        const val LIMIT = 50
    }
}
