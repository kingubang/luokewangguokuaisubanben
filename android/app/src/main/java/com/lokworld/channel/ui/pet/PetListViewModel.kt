package com.lokworld.channel.ui.pet

import androidx.lifecycle.*
import com.lokworld.channel.data.model.Pet
import com.lokworld.channel.data.repository.PetRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PetListViewModel : ViewModel() {
    private val repository = PetRepository()

    private val _pets = MutableLiveData<List<Pet>>()
    val pets: LiveData<List<Pet>> = _pets

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _selectedPets = MutableLiveData<List<Pet>>(emptyList())
    val selectedPets: LiveData<List<Pet>> = _selectedPets

    private var allPets: List<Pet> = emptyList()

    fun loadPets() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getPetList()
                .onSuccess { petList ->
                    allPets = petList
                    _pets.value = petList
                }
                .onFailure { error ->
                    // 处理错误，可以显示 Toast 或 Snackbar
                }
            _isLoading.value = false
        }
    }

    fun searchPets(keyword: String) {
        if (keyword.isEmpty()) {
            _pets.value = allPets
        } else {
            _pets.value = allPets.filter {
                it.name.contains(keyword, ignoreCase = true)
            }
        }
    }

    fun togglePetSelection(pet: Pet) {
        val current = _selectedPets.value ?: emptyList()
        _selectedPets.value = if (current.contains(pet)) {
            current - pet
        } else {
            if (current.size < 2) current + pet else current
        }
    }

    fun getSelectedPets(): List<Pet> = _selectedPets.value ?: emptyList()

    fun clearSelection() {
        _selectedPets.value = emptyList()
    }
}
