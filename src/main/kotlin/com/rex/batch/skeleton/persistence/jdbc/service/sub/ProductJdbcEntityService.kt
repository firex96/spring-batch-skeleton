package com.rex.batch.skeleton.persistence.jdbc.service.sub

import com.rex.batch.skeleton.annotation.CacheableNullSafe
import com.rex.batch.skeleton.persistence.jdbc.repository.sub.ProductJdbcRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true, transactionManager = "subTransactionManager")
@Service
class ProductJdbcEntityService(
    private val productJdbcRepository: ProductJdbcRepository,
) {
    // #region getAllProductIdByCategoryId
    @CacheableNullSafe(value = ["ProductIdList"], key = "#categoryId")
    fun getAllProductIdByCategoryId(categoryId: Long): List<Long> = productJdbcRepository.findAllProductIdByCategoryId(categoryId)
    // #endregion getAllProductIdByCategoryId
}