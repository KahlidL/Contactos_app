package com.cursokotlin.contactos_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cursokotlin.contactos_app.data.local.ContactEntity
import com.cursokotlin.contactos_app.data.repository.ContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ContactViewModel(
    private val repository: ContactRepository
) : ViewModel() {

    val contacts: StateFlow<List<ContactEntity>> =
        repository.getAllContacts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun saveContact(contact: ContactEntity) {
        viewModelScope.launch {
            if (contact.id == 0) {
                repository.insertContact(contact)
            } else {
                repository.updateContact(contact)
            }
        }
    }

    fun deleteContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    suspend fun getContactById(id: Int): ContactEntity? {
        return repository.getContactById(id)
    }
}

class ContactViewModelFactory(
    private val repository: ContactRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ContactViewModel(repository) as T
    }
}