package com.marcus.planner.data.datasource

import com.marcus.planner.data.database.PlannerActivityDAO
import com.marcus.planner.domain.mapper.toDomain
import com.marcus.planner.domain.model.PlannerActivity
import com.marcus.planner.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlannerActivitityLocalDataSourceImpl(
    private val plannerActivityDAO: PlannerActivityDAO) : PlannerActivityLocalDataSource {
    override val plannerActivities: Flow<List<PlannerActivity>>
    get() = plannerActivityDAO.getAll().map {
        entities -> entities.map { entity-> entity.toDomain() }
    }

    override suspend fun insert(plannerActivity: PlannerActivity) {
        plannerActivityDAO.insert(plannerActivity.toEntity(0)) // dao aloca na ultima posicao da tabela
    }

    override suspend fun getByUuid(uuid: String): PlannerActivity = plannerActivityDAO.getByUuid(uuid).toDomain()

    override suspend fun updateIsCompletedByUuid(uuid: String, isCompleted: Boolean) {
        plannerActivityDAO.updateIsCompletedByUuid(uuid, isCompleted)
    }

    override suspend fun update(plannerActivity: PlannerActivity) {
        val entity = plannerActivityDAO.getByUuid(plannerActivity.uuid)
        plannerActivityDAO.update(plannerActivity.toEntity(entity.id))
    }

    override suspend fun deleteByUuid(uuid: String) {
        plannerActivityDAO.deleteByUuid(uuid)
    }

}