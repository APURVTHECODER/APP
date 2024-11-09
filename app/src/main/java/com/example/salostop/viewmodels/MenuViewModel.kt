package com.example.salostop.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salostop.R
import com.example.salostop.models.MenuItem

class MenuViewModel : ViewModel() {

    private val _menuItems = MutableLiveData<List<MenuItem>>()
    val menuItems: LiveData<List<MenuItem>> get() = _menuItems

    init {
        loadMenuItems()
    }
    private fun loadMenuItems() {
        // Hardcoded values
        _menuItems.value = listOf(
            MenuItem("All Categories", 12),
            MenuItem("Miscellaneous", 12),
            MenuItem("College Subjects", 12),
            MenuItem("School Subjects", 12),
            MenuItem("Competitive Exams", 12),
            MenuItem("Placement Help", 12),
        )
    }
}
