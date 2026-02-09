package com.example.weatherapp.firebase

import android.util.Log
import com.example.weatherapp.data.FavoriteCity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FavoritesRepository {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    fun getCurrentUid(): String {
        val uid = auth.currentUser?.uid ?: ""
        Log.d("FavoritesRepo", "Current UID: '$uid'")
        return uid
    }

    private val favoritesRef get() = database.child("favorites").child(getCurrentUid())

    suspend fun addFavorite(city: FavoriteCity) {
        try {
            val uid = getCurrentUid()
            if (uid.isEmpty()) {
                Log.e("FavoritesRepo", "Cannot add favorite: no UID")
                throw Exception("Not authenticated")
            }

            Log.d("FavoritesRepo", "Adding to path: favorites/$uid/${city.cityId}")
            favoritesRef.child(city.cityId).setValue(city).await()
            Log.d("FavoritesRepo", "Favorite added successfully")
        } catch (e: Exception) {
            Log.e("FavoritesRepo", "Add favorite failed", e)
            throw e
        }
    }

    suspend fun updateFavorite(city: FavoriteCity) {
        try {
            Log.d("FavoritesRepo", "Updating favorite: ${city.cityId}")
            favoritesRef.child(city.cityId).setValue(city).await()
        } catch (e: Exception) {
            Log.e("FavoritesRepo", "Update failed", e)
            throw e
        }
    }

    suspend fun deleteFavorite(cityId: String) {
        try {
            Log.d("FavoritesRepo", "Deleting favorite: $cityId")
            favoritesRef.child(cityId).removeValue().await()
        } catch (e: Exception) {
            Log.e("FavoritesRepo", "Delete failed", e)
            throw e
        }
    }

    fun getFavorites(): Flow<List<FavoriteCity>> = callbackFlow {
        val uid = getCurrentUid()
        if (uid.isEmpty()) {
            Log.w("FavoritesRepo", "No UID, empty flow")
            trySend(emptyList())
            return@callbackFlow
        }

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("FavoritesRepo", "Data changed, children count: ${snapshot.childrenCount}")
                val favorites = snapshot.children.mapNotNull { child ->
                    try {
                        val city = child.getValue(FavoriteCity::class.java)
                        city?.copy(cityId = child.key ?: "")
                    } catch (e: Exception) {
                        Log.e("FavoritesRepo", "Parse error for ${child.key}", e)
                        null
                    }
                }
                Log.d("FavoritesRepo", "Parsed ${favorites.size} favorites")
                trySend(favorites)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FavoritesRepo", "Listener cancelled", error.toException())
                close(error.toException())
            }
        }

        favoritesRef.addValueEventListener(listener)
        awaitClose {
            Log.d("FavoritesRepo", "Removing listener")
            favoritesRef.removeEventListener(listener)
        }
    }
}
