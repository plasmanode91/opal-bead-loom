package com.Wagvake1.Gusqet.core.di

import android.content.Context
import com.Wagvake1.Gusqet.data.local.LoomPreferences
import com.Wagvake1.Gusqet.data.repository.LoomRepositoryImpl
import com.Wagvake1.Gusqet.domain.usecase.BuildBeadQueueUseCase
import com.Wagvake1.Gusqet.domain.usecase.EvaluateWeaveUseCase
import com.Wagvake1.Gusqet.domain.usecase.SimulateDropUseCase

object ServiceLocator {

    private var factory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (factory != null) return
        val store = LoomPreferences(context.applicationContext)
        factory = AppViewModelFactory(
            loom = LoomRepositoryImpl(store),
            simulateDrop = SimulateDropUseCase(),
            buildQueue = BuildBeadQueueUseCase(),
            evaluateWeave = EvaluateWeaveUseCase()
        )
    }

    val viewModelFactory: AppViewModelFactory
        get() = factory ?: throw IllegalStateException(ServiceLocator::class.java.name)
}
