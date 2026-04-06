package com.example.kotlinblock14

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FactUiState(
    val isLoading: Boolean = false,
    val fact: String = "Нажмите кнопку, чтобы получить новый факт.",
    val hasFact: Boolean = false
)

class AnimalFactsViewModel : ViewModel() {
    private val facts = listOf(
        "У осьминога три сердца.",
        "Коалы спят до 20 часов в сутки.",
        "Жирафы почти не зевают.",
        "У тигров полосатая не только шерсть, но и кожа.",
        "Дельфины узнают себя в зеркале.",
        "Слоны умеют различать человеческие голоса.",
        "У ленивцев очень медленный обмен веществ.",
        "Пингвины делают предложения с помощью камешка.",
        "Кошки могут вращать ушами почти на 180 градусов.",
        "У коров есть лучшие подруги.",
        "Летучие мыши - единственные млекопитающие, которые умеют летать.",
        "Акулы существовали раньше деревьев.",
        "У морских коньков потомство вынашивает самец.",
        "Крокодилы не умеют высовывать язык.",
        "Вороны умеют запоминать лица людей."
    )

    private val _uiState = MutableStateFlow(FactUiState())
    val uiState: StateFlow<FactUiState> = _uiState.asStateFlow()

    fun getRandomFact(): Flow<String> = flow {
        delay(Random.nextLong(1500L, 3001L))
        emit(facts.random())
    }

    fun loadFact() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            getRandomFact().collect { fact ->
                _uiState.value = FactUiState(
                    isLoading = false,
                    fact = fact,
                    hasFact = true
                )
            }
        }
    }
}

data class CurrencyUiState(
    val rate: Double = 90.5,
    val previousRate: Double = 90.5
)

class CurrencyRateViewModel : ViewModel() {
    private val _rate = MutableStateFlow(CurrencyUiState())
    val rate: StateFlow<CurrencyUiState> = _rate.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                generateRate()
            }
        }
    }

    fun refreshNow() {
        viewModelScope.launch {
            generateRate()
        }
    }

    private fun generateRate() {
        val current = _rate.value.rate
        val next = (90.5 + Random.nextDouble(-2.0, 2.0))
        _rate.value = CurrencyUiState(
            rate = String.format("%.2f", next).replace(',', '.').toDouble(),
            previousRate = current
        )
    }
}

@Immutable
data class CompassUiState(
    val azimuth: Float = 0f,
    val hasSensor: Boolean = true
)

class CompassViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CompassUiState())
    val uiState: StateFlow<CompassUiState> = _uiState.asStateFlow()

    fun updateAzimuth(value: Float) {
        _uiState.value = _uiState.value.copy(azimuth = value)
    }

    fun setSensorUnavailable() {
        _uiState.value = CompassUiState(
            azimuth = 0f,
            hasSensor = false
        )
    }
}
