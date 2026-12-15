package com.example.yeddit.profilesettings

import com.example.yeddit.auth.network.AuthUser

interface ProfileRepository {
    suspend fun getProfile(user: AuthUser): ProfileData
    suspend fun saveProfile(profile: ProfileData)
}