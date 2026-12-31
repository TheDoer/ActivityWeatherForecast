package com.adonis.activityweatherforecast.domain.model

object SuitabilityCalculator {

    fun calculateScores(
        temperatureMax: Double,
        temperatureMin: Double,
        precipitationProbability: Int,
        windSpeedMax: Double,
        uvIndexMax: Double,
        cloudCoverAvg: Int,
        snowfallSum: Double,
    ): Map<ActivityType, ActivitySuitability> {
        return mapOf(
            ActivityType.SKIING to skiing(temperatureMax, snowfallSum, windSpeedMax),
            ActivityType.SURFING to surfing(temperatureMax, windSpeedMax, precipitationProbability),
            ActivityType.OUTDOOR_SIGHTSEEING to outdoor(
                temperatureMax,
                temperatureMin,
                precipitationProbability,
                windSpeedMax,
                uvIndexMax,
                cloudCoverAvg,
            ),
            ActivityType.INDOOR_SIGHTSEEING to indoor(precipitationProbability, cloudCoverAvg),
        )
    }

    private fun skiing(tempMax: Double, snowfall: Double, wind: Double): ActivitySuitability {
        // No fresh snow caps skiing at Poor: the API reports new snowfall, not snow depth.
        if (snowfall < 1.0) {
            val factors = listOf(
                FactorScore(SuitabilityFactor.SNOWFALL, 0, 40),
                FactorScore(
                    SuitabilityFactor.TEMPERATURE,
                    when {
                        tempMax < 0 -> 10
                        tempMax < 5 -> 5
                        else -> 0
                    },
                    30,
                ),
                FactorScore(
                    SuitabilityFactor.WIND,
                    when {
                        wind < 15 -> 10
                        wind < 25 -> 5
                        else -> 0
                    },
                    30,
                ),
            )
            return suitability(
                ActivityType.SKIING,
                factors,
                skiingReason(tempMax, snowfall, wind),
            )
        }

        val factors = listOf(
            FactorScore(
                SuitabilityFactor.SNOWFALL,
                when {
                    snowfall > 20 -> 40
                    snowfall > 10 -> 35
                    snowfall > 5 -> 30
                    else -> 20
                },
                40,
            ),
            FactorScore(
                SuitabilityFactor.TEMPERATURE,
                when {
                    tempMax < -10 -> 20
                    tempMax < 0 -> 30
                    tempMax < 5 -> 25
                    tempMax < 10 -> 10
                    else -> 0
                },
                30,
            ),
            FactorScore(
                SuitabilityFactor.WIND,
                when {
                    wind < 10 -> 30
                    wind < 20 -> 25
                    wind < 30 -> 15
                    wind < 40 -> 5
                    else -> 0
                },
                30,
            ),
        )
        return suitability(
            ActivityType.SKIING,
            factors,
            skiingReason(tempMax, snowfall, wind),
        )
    }

    private fun skiingReason(tempMax: Double, snowfall: Double, wind: Double): SuitabilityReason {
        return when {
            snowfall > 10 && tempMax < 5 -> SuitabilityReason.SKIING_EXCELLENT
            snowfall >= 1 && tempMax < 10 -> SuitabilityReason.SKIING_GOOD_SNOW
            snowfall < 1 && tempMax < 5 -> SuitabilityReason.SKIING_NO_SNOW
            tempMax >= 10 -> SuitabilityReason.SKIING_TOO_WARM
            wind >= 30 -> SuitabilityReason.SKIING_TOO_WINDY
            else -> SuitabilityReason.SKIING_NO_SNOW
        }
    }

    private fun surfing(tempMax: Double, wind: Double, precipitation: Int): ActivitySuitability {
        val factors = listOf(
            FactorScore(
                SuitabilityFactor.WIND,
                when {
                    wind in 15.0..25.0 -> 40
                    wind in 10.0..15.0 || wind in 25.0..35.0 -> 30
                    wind in 5.0..10.0 || wind in 35.0..45.0 -> 15
                    else -> 5
                },
                40,
            ),
            FactorScore(
                SuitabilityFactor.TEMPERATURE,
                when {
                    tempMax in 20.0..30.0 -> 30
                    tempMax in 15.0..20.0 || tempMax in 30.0..35.0 -> 20
                    tempMax in 10.0..15.0 -> 10
                    else -> 0
                },
                30,
            ),
            FactorScore(
                SuitabilityFactor.PRECIPITATION,
                when {
                    precipitation < 10 -> 30
                    precipitation < 30 -> 20
                    precipitation < 50 -> 10
                    else -> 0
                },
                30,
            ),
        )
        return suitability(
            ActivityType.SURFING,
            factors,
            surfingReason(tempMax, wind, precipitation),
        )
    }

    private fun surfingReason(tempMax: Double, wind: Double, precipitation: Int): SuitabilityReason {
        return when {
            wind in 15.0..25.0 && tempMax >= 20 -> SuitabilityReason.SURFING_IDEAL
            wind in 10.0..35.0 && precipitation < 30 -> SuitabilityReason.SURFING_GOOD_WIND
            precipitation >= 50 -> SuitabilityReason.SURFING_RAIN
            tempMax < 15 -> SuitabilityReason.SURFING_COLD
            else -> SuitabilityReason.SURFING_WIND_CONDITIONS
        }
    }

    private fun outdoor(
        tempMax: Double,
        tempMin: Double,
        precipitation: Int,
        wind: Double,
        uvIndex: Double,
        cloudCover: Int,
    ): ActivitySuitability {
        val avgTemp = (tempMax + tempMin) / 2
        val factors = listOf(
            FactorScore(
                SuitabilityFactor.TEMPERATURE,
                when {
                    avgTemp in 18.0..26.0 -> 25
                    avgTemp in 14.0..18.0 || avgTemp in 26.0..30.0 -> 20
                    avgTemp in 10.0..14.0 || avgTemp in 30.0..35.0 -> 10
                    else -> 0
                },
                25,
            ),
            FactorScore(
                SuitabilityFactor.PRECIPITATION,
                when {
                    precipitation < 10 -> 25
                    precipitation < 25 -> 20
                    precipitation < 50 -> 10
                    else -> 0
                },
                25,
            ),
            FactorScore(
                SuitabilityFactor.WIND,
                when {
                    wind < 15 -> 20
                    wind < 25 -> 15
                    wind < 35 -> 10
                    else -> 0
                },
                20,
            ),
            FactorScore(
                SuitabilityFactor.UV_INDEX,
                when {
                    uvIndex in 3.0..6.0 -> 15
                    uvIndex in 1.0..3.0 || uvIndex in 6.0..8.0 -> 10
                    else -> 5
                },
                15,
            ),
            FactorScore(
                SuitabilityFactor.CLOUD_COVER,
                when {
                    cloudCover in 10..40 -> 15
                    cloudCover < 10 -> 10
                    cloudCover in 40..70 -> 10
                    else -> 5
                },
                15,
            ),
        )
        return suitability(
            ActivityType.OUTDOOR_SIGHTSEEING,
            factors,
            outdoorReason(avgTemp, precipitation, wind),
        )
    }

    private fun outdoorReason(
        avgTemp: Double,
        precipitation: Int,
        wind: Double,
    ): SuitabilityReason {
        return when {
            avgTemp in 18.0..26.0 && precipitation < 20 -> SuitabilityReason.OUTDOOR_IDEAL
            precipitation >= 50 -> SuitabilityReason.OUTDOOR_RAIN
            wind >= 30 -> SuitabilityReason.OUTDOOR_WINDY
            avgTemp > 30 -> SuitabilityReason.OUTDOOR_HOT
            avgTemp < 10 -> SuitabilityReason.OUTDOOR_COLD
            else -> SuitabilityReason.OUTDOOR_MIXED
        }
    }

    private fun indoor(precipitation: Int, cloudCover: Int): ActivitySuitability {
        val factors = listOf(
            // Indoor activities stay viable in any weather, so the score starts at 50.
            FactorScore(SuitabilityFactor.BASE, 50, 50),
            FactorScore(
                SuitabilityFactor.PRECIPITATION,
                when {
                    precipitation > 70 -> 30
                    precipitation > 50 -> 25
                    precipitation > 30 -> 15
                    precipitation > 10 -> 5
                    else -> 0
                },
                30,
            ),
            FactorScore(
                SuitabilityFactor.CLOUD_COVER,
                when {
                    cloudCover > 80 -> 20
                    cloudCover > 60 -> 15
                    cloudCover > 40 -> 10
                    else -> 0
                },
                20,
            ),
        )
        return suitability(
            ActivityType.INDOOR_SIGHTSEEING,
            factors,
            indoorReason(precipitation, cloudCover),
        )
    }

    private fun indoorReason(precipitation: Int, cloudCover: Int): SuitabilityReason {
        return when {
            precipitation >= 60 -> SuitabilityReason.INDOOR_RAIN
            cloudCover >= 70 -> SuitabilityReason.INDOOR_CLOUDY
            precipitation < 20 && cloudCover < 40 -> SuitabilityReason.INDOOR_NICE_OUTSIDE
            else -> SuitabilityReason.INDOOR_DEFAULT
        }
    }

    private fun suitability(
        activityType: ActivityType,
        factors: List<FactorScore>,
        reason: SuitabilityReason,
    ): ActivitySuitability {
        return ActivitySuitability(
            activityType = activityType,
            score = factors.sumOf { it.points }.coerceIn(0, 100),
            factors = factors,
            reason = reason,
        )
    }
}
