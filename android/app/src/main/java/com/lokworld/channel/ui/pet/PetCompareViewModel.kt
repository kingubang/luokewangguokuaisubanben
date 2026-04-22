package com.lokworld.channel.ui.pet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lokworld.channel.data.model.Pet
import com.lokworld.channel.data.model.PetCompareResult
import com.lokworld.channel.data.repository.PetRepository
import kotlinx.coroutines.launch

class PetCompareViewModel : ViewModel() {
    private val repository = PetRepository()

    private val _pet1 = MutableLiveData<Pet?>()
    val pet1: LiveData<Pet?> = _pet1

    private val _pet2 = MutableLiveData<Pet?>()
    val pet2: LiveData<Pet?> = _pet2

    private val _compareResults = MutableLiveData<List<PetCompareResult>>()
    val compareResults: LiveData<List<PetCompareResult>> = _compareResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadCompare(pet1Id: Long, pet2Id: Long) {
        viewModelScope.launch {
            _isLoading.value = true

            // Load both pets
            val pet1Result = repository.getPetDetail(pet1Id)
            val pet2Result = repository.getPetDetail(pet2Id)

            pet1Result.onSuccess { _pet1.value = it }
            pet2Result.onSuccess { _pet2.value = it }

            // Generate comparison results
            if (pet1Result.isSuccess && pet2Result.isSuccess) {
                val p1 = pet1Result.getOrNull()!!
                val p2 = pet2Result.getOrNull()!!

                val results = mutableListOf<PetCompareResult>()

                // HP
                results.add(PetCompareResult(p1, "生命", "${p1.hp}", p1.hp > p2.hp))
                results.add(PetCompareResult(p2, "生命", "${p2.hp}", p2.hp > p1.hp))

                // Attack
                results.add(PetCompareResult(p1, "攻击", "${p1.attack}", p1.attack > p2.attack))
                results.add(PetCompareResult(p2, "攻击", "${p2.attack}", p2.attack > p1.attack))

                // Defense
                results.add(PetCompareResult(p1, "防御", "${p1.defense}", p1.defense > p2.defense))
                results.add(PetCompareResult(p2, "防御", "${p2.defense}", p2.defense > p1.defense))

                // Speed
                results.add(PetCompareResult(p1, "速度", "${p1.speed}", p1.speed > p2.speed))
                results.add(PetCompareResult(p2, "速度", "${p2.speed}", p2.speed > p1.speed))

                // Growth Rate
                results.add(PetCompareResult(p1, "成长率", "${p1.growthRate}", p1.growthRate > p2.growthRate))
                results.add(PetCompareResult(p2, "成长率", "${p2.growthRate}", p2.growthRate > p1.growthRate))

                _compareResults.value = results
            }

            _isLoading.value = false
        }
    }
}
