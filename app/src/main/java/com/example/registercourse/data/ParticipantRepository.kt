package com.example.registercourse.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class ParticipantRepository(context: Context) {
    private val dao = ParticipantDatabase.getDatabase(context).participantDao()
    
    suspend fun insertParticipant(participant: Participant) {
        dao.insertParticipant(participant)
    }
    
    suspend fun getParticipantById(userId: Int): Participant? {
        return dao.getParticipantById(userId)
    }
    
    fun getParticipantByIdFlow(userId: Int): Flow<Participant?> {
        return dao.getParticipantByIdFlow(userId)
    }
    
    suspend fun checkUserIdExists(userId: Int): Boolean {
        return dao.countById(userId) > 0
    }
}
