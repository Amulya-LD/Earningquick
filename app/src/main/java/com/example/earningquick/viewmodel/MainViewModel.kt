package com.example.earningquick.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.earningquick.model.HistoryModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class UploadStatus {
    IDLE,
    LOADING,
    SUCCESS,
    ERROR
}

class MainViewModel : ViewModel() {
    private val _name = MutableLiveData<String>()
    val name: LiveData<String> = _name

    private val _email = MutableLiveData<String>()
    val email: LiveData<String> = _email

    private val _age = MutableLiveData<String>()
    val age: LiveData<String> = _age

    private val _gender = MutableLiveData<String>()
    val gender: LiveData<String> = _gender

    private val _coins = MutableLiveData<Long>()
    val coins: LiveData<Long> = _coins

    private val _profileImage = MutableLiveData<String>()
    val profileImage: LiveData<String> = _profileImage

    private val _history = MutableLiveData<ArrayList<HistoryModel>>()
    val history: LiveData<ArrayList<HistoryModel>> = _history

    private val _profileImageUploadStatus = MutableLiveData<UploadStatus>()
    val profileImageUploadStatus: LiveData<UploadStatus> = _profileImageUploadStatus

    private val db = Firebase.firestore
    private val auth = FirebaseAuth.getInstance()

    private var userListener: ListenerRegistration? = null
    private var historyListener: ListenerRegistration? = null

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user != null) {
            // User is signed in, fetch their data
            fetchUserDetails(user)
        } else {
            // User is signed out, clear their data and listeners
            clearUserDetails()
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
        _profileImageUploadStatus.value = UploadStatus.IDLE
        addSampleHistory()
    }

    private fun addSampleHistory() {
        val sampleHistory = arrayListOf(
            HistoryModel("Daily Reward", "10/10/2023, 10:00:00", "100", true),
            HistoryModel("Spin Wheel", "10/10/2023, 11:00:00", "50", true),
            HistoryModel("Redeemed Gift Card", "10/10/2023, 12:00:00", "500", false),
            HistoryModel("Daily Reward", "11/10/2023, 10:00:00", "100", true),
            HistoryModel("Spin Wheel", "11/10/2023, 11:00:00", "25", true)
        )
        _history.value = sampleHistory
    }

    private fun fetchUserDetails(user: FirebaseUser) {
        // Remove any existing listeners to avoid duplicates
        userListener?.remove()
        historyListener?.remove()

        val userDoc = db.collection("users").document(user.uid)
        userListener = userDoc.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("MainViewModel", "Error listening to user document", error)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                _name.value = snapshot.getString("name") ?: ""
                _email.value = snapshot.getString("email") ?: ""
                _age.value = snapshot.getString("age") ?: ""
                _gender.value = snapshot.getString("gender") ?: ""
                _coins.value = snapshot.getLong("coins") ?: 0L
                _profileImage.value = snapshot.getString("profileImage") ?: ""
            }
        }

        val historyCollection = userDoc.collection("history")
        historyListener = historyCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("MainViewModel", "Error fetching history: ", error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val historyList = ArrayList<HistoryModel>()
                for (document in snapshot.documents) {
                    val historyItem = document.toObject(HistoryModel::class.java)
                    if (historyItem != null) {
                        historyList.add(historyItem)
                    } else {
                        Log.w("MainViewModel", "History item could not be parsed: ${document.id}")
                    }
                }
                val sdf = SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault())
                 try {
                        historyList.sortByDescending { sdf.parse(it.timestamp) }
                    } catch (e: Exception) {
                        Log.e("MainViewModel", "Error parsing and sorting history timestamps", e)
                    }
                _history.value = historyList
            }
        }
    }
    
    fun setUserDetails(name: String, email: String, age: String, gender: String) {
        _name.value = name
        _email.value = email
        _age.value = age
        _gender.value = gender

        // Save to Firestore
        val user = auth.currentUser
        if (user != null) {
            val userDoc = db.collection("users").document(user.uid)
            val updates = mapOf(
                "name" to name,
                "email" to email,
                "age" to age,
                "gender" to gender
            )
            userDoc.update(updates)
        }
    }

    fun uploadProfileImage(uri: Uri) {
        _profileImageUploadStatus.value = UploadStatus.LOADING
        val user = auth.currentUser
        if (user != null) {
            val storageRef = FirebaseStorage.getInstance().reference.child("profile_images/${user.uid}")
            storageRef.putFile(uri)
                .addOnSuccessListener { 
                    storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        val userDoc = db.collection("users").document(user.uid)
                        userDoc.update("profileImage", downloadUri.toString())
                            .addOnSuccessListener { _profileImageUploadStatus.value = UploadStatus.SUCCESS }
                            .addOnFailureListener { _profileImageUploadStatus.value = UploadStatus.ERROR }
                    }
                }
                .addOnFailureListener { 
                    _profileImageUploadStatus.value = UploadStatus.ERROR
                }
        }
    }

    fun resetUploadStatus() {
        _profileImageUploadStatus.value = UploadStatus.IDLE
    }

    private fun clearUserDetails() {
        userListener?.remove()
        historyListener?.remove()
        _name.value = ""
        _email.value = ""
        _age.value = ""
        _gender.value = ""
        _coins.value = 0L
        _profileImage.value = ""
        _history.value = arrayListOf()
    }

    fun updateCoins(coinsToAdd: Int, reason: String) {
        val user = auth.currentUser
        if (user != null) {
            val userDoc = db.collection("users").document(user.uid)
            userDoc.update("coins", FieldValue.increment(coinsToAdd.toLong()))

            val historyCollection = userDoc.collection("history")
            val historyItem = HistoryModel(
                title = reason,
                timestamp = SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault()).format(Date()),
                amount = abs(coinsToAdd).toString(),
                isCredit = coinsToAdd > 0
            )
            historyCollection.add(historyItem)
        }
    }

    fun withdrawCoins(amount: Int) {
        val user = auth.currentUser
        if (user != null) {
            val userDoc = db.collection("users").document(user.uid)
            userDoc.update("coins", FieldValue.increment(-amount.toLong()))

            val historyCollection = userDoc.collection("history")
            val historyItem = HistoryModel(
                title = "Withdrawal",
                timestamp = SimpleDateFormat("dd/MM/yyyy, HH:mm:ss", Locale.getDefault()).format(Date()),
                amount = amount.toString(),
                isCredit = false
            )
            historyCollection.add(historyItem)
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
        userListener?.remove()
        historyListener?.remove()
    }
}