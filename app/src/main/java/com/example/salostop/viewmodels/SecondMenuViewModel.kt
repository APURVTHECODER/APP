package com.example.salostop.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.salostop.models.MenuItem

class SecondMenuViewModel : ViewModel() {

    private val _menuItems = MutableLiveData<List<MenuItem>>()
    val menuItems: LiveData<List<MenuItem>> get() = _menuItems

    init {
        loadMenuItems()
    }
    private fun loadMenuItems() {
        // Hardcoded values
        _menuItems.value = listOf(
            MenuItem("Middle School", 12),
            MenuItem("High School", 12),
            MenuItem("Engineering", 12),
            MenuItem("Law", 12),
            MenuItem("Medicine", 12),
            MenuItem("Humanity", 12),
            MenuItem("Management", 12),
            MenuItem("Sciences", 12),
            MenuItem("JEE", 12),
            MenuItem("NEET", 12),
            MenuItem("CLAT", 12),
            MenuItem("CAT", 12),
            MenuItem("UPSC", 12),
            MenuItem("GMAT/GRE", 12),
            MenuItem("GATE", 12),
            MenuItem("TOEFL", 12),
            MenuItem("DEFENCE", 12),
            MenuItem("DSA/CODING", 12),
            MenuItem("AI/ML", 12),
            MenuItem("Full Stack", 12),
            MenuItem("Data Analytics", 12),
            MenuItem("Aptitude", 12),
            MenuItem("Electronics core", 12),
            MenuItem("Other", 12),
            // Add more items as needed
        )
    }
}