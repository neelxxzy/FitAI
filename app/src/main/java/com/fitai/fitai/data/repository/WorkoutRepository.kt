package com.fitai.fitai.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.fitai.fitai.data.local.WorkoutDao
import com.fitai.fitai.data.model.Workout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class WorkoutRepository(
    private val workoutDao: WorkoutDao,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val workoutsCollection = firestore.collection("workouts")

    // READ — stream from local Room cache (fast, offline-friendly)
    fun getWorkouts(userId: String): Flow<List<Workout>> =
        workoutDao.getWorkoutsByUser(userId)

    // CREATE
    suspend fun addWorkout(workout: Workout) {
        workoutsCollection.document(workout.id).set(workout).await()
        workoutDao.insertWorkout(workout)
    }

    // UPDATE
    suspend fun updateWorkout(workout: Workout) {
        workoutsCollection.document(workout.id).set(workout).await()
        workoutDao.updateWorkout(workout)
    }

    // DELETE
    suspend fun deleteWorkout(workout: Workout) {
        workoutsCollection.document(workout.id).delete().await()
        workoutDao.deleteWorkout(workout)
    }

    // Sync Firestore into Room on app start
    suspend fun syncFromFirestore(userId: String) {
        val snapshot = workoutsCollection
            .whereEqualTo("userId", userId)
            .get().await()
        val workouts = snapshot.toObjects(Workout::class.java)
        workouts.forEach { workoutDao.insertWorkout(it) }
    }
}
