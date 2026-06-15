package com.example.taskmate.util

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.net.UnknownHostException

/**
 * Converts raw exceptions into friendly, user-facing Indonesian messages.
 *
 * SECURITY: we never surface raw Firebase/technical error strings to the user.
 */
object ErrorMessages {

    fun forAuth(throwable: Throwable?): String = when (throwable) {
        is FirebaseAuthWeakPasswordException ->
            "Password terlalu lemah. Gunakan minimal 6 karakter."
        is FirebaseAuthInvalidCredentialsException ->
            "Email atau password salah."
        is FirebaseAuthInvalidUserException ->
            "Akun tidak ditemukan atau telah dinonaktifkan."
        is FirebaseAuthUserCollisionException ->
            "Email sudah terdaftar. Silakan login."
        is UnknownHostException ->
            "Tidak ada koneksi internet. Periksa jaringan Anda."
        else -> "Terjadi kesalahan. Silakan coba lagi."
    }

    fun forData(throwable: Throwable?): String = when (throwable) {
        is FirebaseFirestoreException -> when (throwable.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Anda tidak memiliki akses ke data ini."
            FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Tidak ada koneksi internet. Periksa jaringan Anda."
            FirebaseFirestoreException.Code.NOT_FOUND ->
                "Data tidak ditemukan."
            else -> "Gagal memproses data. Silakan coba lagi."
        }
        is UnknownHostException ->
            "Tidak ada koneksi internet. Periksa jaringan Anda."
        else -> "Terjadi kesalahan. Silakan coba lagi."
    }
}
