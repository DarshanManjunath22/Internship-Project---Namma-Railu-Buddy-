package com.nammarailu.buddy.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.data.model.District
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.model.Train
import com.nammarailu.buddy.data.prefs.UserPrefs
import com.nammarailu.buddy.data.repository.TrainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val repo: TrainRepository,
    private val prefs: UserPrefs
) : ViewModel() {

    val districts: Flow<List<District>> = repo.observeDistricts()

    val selectedDistrict = MutableStateFlow<District?>(null)
    val selectedStation  = MutableStateFlow<Station?>(null)
    val selectedTrain    = MutableStateFlow<Train?>(null)
    val selectedDestination = MutableStateFlow<Station?>(null)

    val stations = MutableStateFlow<List<Station>>(emptyList())
    val trains   = MutableStateFlow<List<Train>>(emptyList())
    val destinations = MutableStateFlow<List<Station>>(emptyList())

    fun pickDistrict(d: District) {
        selectedDistrict.value = d
        selectedStation.value = null
        selectedTrain.value = null
        selectedDestination.value = null
        viewModelScope.launch { stations.value = repo.stationsForDistrict(d.code) }
    }

    fun pickStation(s: Station) {
        selectedStation.value = s
        selectedTrain.value = null
        selectedDestination.value = null
        viewModelScope.launch { trains.value = repo.trainsForStation(s.code) }
    }

    fun pickTrain(t: Train) {
        selectedTrain.value = t
        selectedDestination.value = null
        viewModelScope.launch {
            // Destinations = stations on the route after the selected boarding station (if known),
            // otherwise show all route stations except the source.
            val boarding = selectedStation.value?.code
            val codes = t.routeStations.let { route ->
                if (boarding == null) route.drop(1)
                else {
                    val idx = route.indexOf(boarding)
                    if (idx >= 0) route.drop(idx + 1) else route.drop(1)
                }
            }
            destinations.value = repo.stations(codes)
        }
    }

    fun pickDestination(s: Station) { selectedDestination.value = s }

    suspend fun finalize() {
        prefs.saveSelection(
            districtCode = selectedDistrict.value?.code,
            homeStation  = selectedStation.value?.code,
            activeTrain  = selectedTrain.value?.number,
            destination  = selectedDestination.value?.code,
            onboarded    = true
        )
    }

    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val app = NammaRailuApp.instance
            return OnboardingViewModel(app.trainRepository, app.userPrefs) as T
        }
    }
}
