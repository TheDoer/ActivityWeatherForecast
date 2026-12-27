package com.adonis.activityweatherforecast.data.di

import com.adonis.activityweatherforecast.domain.repository.CityRepository
import com.adonis.activityweatherforecast.domain.repository.ForecastRepository
import com.adonis.activityweatherforecast.domain.usecase.GetActivitySuitabilityUseCase
import com.adonis.activityweatherforecast.domain.usecase.GetForecastUseCase
import com.adonis.activityweatherforecast.domain.usecase.SearchCitiesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object UseCaseModule {

    @Provides
    @ViewModelScoped
    fun provideSearchCitiesUseCase(cityRepository: CityRepository): SearchCitiesUseCase {
        return SearchCitiesUseCase(cityRepository)
    }

    @Provides
    @ViewModelScoped
    fun provideGetForecastUseCase(forecastRepository: ForecastRepository): GetForecastUseCase {
        return GetForecastUseCase(forecastRepository)
    }

    @Provides
    @ViewModelScoped
    fun provideGetActivitySuitabilityUseCase(): GetActivitySuitabilityUseCase {
        return GetActivitySuitabilityUseCase()
    }
}
