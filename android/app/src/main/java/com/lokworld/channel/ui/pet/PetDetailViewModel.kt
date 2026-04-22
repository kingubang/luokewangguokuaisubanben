package com.lokworld.channel.ui.pet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.Pet
import com.lokworld.channel.data.repository.PetRepository
import kotlinx.coroutines.launch

class PetDetailViewModel : ViewModel() {
    private val repository = PetRepository()

    private val _pet = MutableLiveData<Pet>()
    val pet: LiveData<Pet> = _pet

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadPetDetail(petId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            repository.getPetDetail(petId)
                .onSuccess { pet ->
                    _pet.value = pet
                }
                .onFailure { exception ->
                    _error.value = exception.message
                }

            _isLoading.value = false
        }
    }
}
