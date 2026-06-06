package com.example.projekakhir.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ProfileState {
    object Loading : ProfileState()
    object Success : ProfileState()
    object UpdateSuccess : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModel: ViewModel(){
    private val repository = HomeRepository()

    private val _fullName = MutableStateFlow("Pengguna")
    val fullName: StateFlow<String> = _fullName

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState

    private val _avatarUrl = MutableStateFlow<String?>(null)
    val avatarUrl: StateFlow<String?> = _avatarUrl


    init {
        fetchProfile()
    }

    fun fetchProfile() {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            val result = repository.getUserProfile()
            if (result.isSuccess) {
                val profile = result.getOrNull()
                _fullName.value = profile?.fullName ?: "Pengguna"
                _avatarUrl.value = profile?.avatarUrl ?: null
                _profileState.value = ProfileState.Success
            } else {
                val error = result.exceptionOrNull()?.localizedMessage ?: "Gagal memuat profile"
                _profileState.value = ProfileState.Error(error)
            }
        }
    }

    fun updateProfile(newName: String, avatarByte: ByteArray? = null) {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading

            var newAvatarUrl: String? = null

            if (avatarByte != null){
                val userId = repository.getCurrentUserIdPublic()
                val uploadResult = repository.uploadAvatar(avatarByte, userId)
                if (uploadResult.isSuccess) {
                    newAvatarUrl =uploadResult.getOrNull()
                }
            }

            val result = repository.updateUserProfile(newName, newAvatarUrl)
            if (result.isSuccess) {
                _fullName.value = newName
                if (newAvatarUrl != null) _avatarUrl.value = newAvatarUrl
                _profileState.value = ProfileState.UpdateSuccess
            } else {
                val error = result.exceptionOrNull()?.localizedMessage ?: "Gagal update profile"
                _profileState.value = ProfileState.Error(error)
            }
        }
    }
}