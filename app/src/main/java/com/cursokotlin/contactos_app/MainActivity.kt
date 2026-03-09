package com.cursokotlin.contactos_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cursokotlin.contactos_app.data.local.ContactDatabase
import com.cursokotlin.contactos_app.data.repository.ContactRepository
import com.cursokotlin.contactos_app.navigation.AppNavigation
import com.cursokotlin.contactos_app.ui.theme.Contactos_appTheme
import com.cursokotlin.contactos_app.viewmodel.ContactViewModel
import com.cursokotlin.contactos_app.viewmodel.ContactViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = ContactDatabase.getDatabase(applicationContext)
        val repository = ContactRepository(database.contactDao())
        val factory = ContactViewModelFactory(repository)

        setContent {
            Contactos_appTheme {
                val viewModel: ContactViewModel = viewModel(factory = factory)
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}