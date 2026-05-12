package com.example.prathamchikitse.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.prathamchikitse.model.EmergencyContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {
    private val contactDao = AppDatabase.getDatabase(application).contactDao()
    val allContacts: Flow<List<EmergencyContact>> = contactDao.getAllContacts()

    fun addContact(name: String, phone: String) {
        viewModelScope.launch {
            contactDao.insertContact(EmergencyContact(name = name, phone = phone))
        }
    }

    fun deleteContact(contact: EmergencyContact) {
        viewModelScope.launch {
            contactDao.deleteContact(contact)
        }
    }
}
