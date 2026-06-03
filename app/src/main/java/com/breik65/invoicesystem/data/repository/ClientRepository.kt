package com.breik65.invoicesystem.data.repository

import com.breik65.invoicesystem.data.database.dao.ClientDao
import com.breik65.invoicesystem.data.database.entities.Client
import kotlinx.coroutines.flow.Flow

class ClientRepository(private val dao: ClientDao) {
    fun getAll(): Flow<List<Client>> = dao.getAll()
    fun search(query: String): Flow<List<Client>> = dao.search(query)
    suspend fun getById(id: Long): Client? = dao.getById(id)
    suspend fun save(client: Client): Long = dao.insert(client)
    suspend fun update(client: Client) = dao.update(client)
    suspend fun delete(client: Client) = dao.delete(client)
}
