package com.cursokotlin.contactos_app.data.repository

import com.cursokotlin.contactos_app.data.local.ContactDao
import com.cursokotlin.contactos_app.data.local.ContactEntity
import kotlinx.coroutines.flow.Flow

class ContactRepository(private val dao: ContactDao) {

    fun getAllContacts(): Flow<List<ContactEntity>> = dao.getAllContacts()

    suspend fun getContactById(id: Int): ContactEntity? = dao.getContactById(id)

    suspend fun insertContact(contact: ContactEntity) = dao.insertContact(contact)

    suspend fun updateContact(contact: ContactEntity) = dao.updateContact(contact)

    suspend fun deleteContact(contact: ContactEntity) = dao.deleteContact(contact)
}