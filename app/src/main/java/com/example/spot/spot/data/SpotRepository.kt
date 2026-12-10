package com.example.spot.spot.data

import com.example.spot.auth.data.local.*
import com.example.spot.core.NetworkMonitor
import java.io.IOException
import com.example.spot.spot.data.local.*
import com.example.spot.spot.data.remote.SpotService
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.util.UUID

class SpotRepository(private val service: SpotService, private val dao: SpotDao, private val session: SessionDataStore, private val network: NetworkMonitor) {
    private val mutex = Mutex()

    private fun requireOnline() {
        if (!network.isOnline()) throw IOException("Offline mode")
    }

    fun observe(owner: String) = dao.observeAll(owner).map { rows -> rows.map { it.toSpot() } }

    suspend fun sync(s: Session): Int = mutex.withLock {
        requireOnline()
        val auth = "Bearer ${s.token}"
        for (row in dao.pending(s.owner)) {
            check(session.get() == s)
            requireOnline()
            val request = SpotRequest(row.name, row.description, row.category, row.latitude, row.longitude, row.isFavorite)
            val saved = if (row.pending == 1) {
                service.create(auth, request.copy(clientId = row.id))
            } else {
                service.update(auth, row.id, request)
            }
            check(saved._id == row.id)
            dao.insert(listOf(saved.toEntity(s.owner)))
        }
        val spots = mutableListOf<Spot>()
        var page = 1
        do {
            requireOnline()
            val response = service.find(auth, page)
            spots.addAll(response.items)
            page++
        } while (response.hasMore)
        if (session.get() == s) dao.replaceAll(s.owner, spots.map { it.toEntity(s.owner) })
        spots.size
    }

    suspend fun read(s: Session, id: String): Spot = mutex.withLock {
        dao.read(s.owner, id)?.toSpot() ?: run {
            requireOnline()
            service.read("Bearer ${s.token}", id)
        }.also {
            if (session.get() == s) dao.insert(listOf(it.toEntity(s.owner)))
        }
    }

    suspend fun save(s: Session, id: String?, spot: SpotRequest): Spot = mutex.withLock {
        check(session.get() == s)
        val old = id?.let { dao.read(s.owner, it) }
        val local = Spot(id ?: UUID.randomUUID().toString(), spot.name, spot.description,
            spot.category, spot.latitude, spot.longitude, old?.createdAt ?: Instant.now().toString(), spot.isFavorite)
        val pending = if (id == null || old?.pending == 1) 1 else 2
        dao.insert(listOf(local.toEntity(s.owner).copy(pending = pending)))
        local
    }
}
