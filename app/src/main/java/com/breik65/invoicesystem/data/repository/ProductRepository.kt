package com.breik65.invoicesystem.data.repository

import com.breik65.invoicesystem.data.database.dao.ProductDao
import com.breik65.invoicesystem.data.database.entities.Product
import kotlinx.coroutines.flow.Flow

class ProductRepository(private val dao: ProductDao) {
    fun getAll(): Flow<List<Product>> = dao.getAll()
    fun search(query: String): Flow<List<Product>> = dao.search(query)
    suspend fun getById(id: Long): Product? = dao.getById(id)
    suspend fun save(product: Product): Long = dao.insert(product)
    suspend fun update(product: Product) = dao.update(product)
    suspend fun delete(product: Product) = dao.delete(product)
}
