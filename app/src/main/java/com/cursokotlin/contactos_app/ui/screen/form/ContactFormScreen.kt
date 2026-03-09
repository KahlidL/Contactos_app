package com.cursokotlin.contactos_app.ui.screen.form

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cursokotlin.contactos_app.R
import com.cursokotlin.contactos_app.data.local.ContactEntity
import com.cursokotlin.contactos_app.viewmodel.ContactViewModel

private data class CountryOption(
    val iso: String,
    val code: String,
    val flag: String,
    val label: String
)

private val supportedCountries = listOf(
    CountryOption("MX", "+52", "🇲🇽", "México"),
    CountryOption("US", "+1", "🇺🇸", "USA")
)

private fun getCountryByIso(iso: String): CountryOption {
    return supportedCountries.find { it.iso == iso } ?: supportedCountries.first()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactFormScreen(
    navController: NavController,
    viewModel: ContactViewModel,
    contactId: Int
) {
    val isEditing = contactId != 0

    val availablePhotos = listOf(
        R.drawable.avatar_contact,
        R.drawable.avatar_contact2,
        R.drawable.spiderman1,
        R.drawable.spiderman2,
        R.drawable.spiderman3
    )

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var photoRes by remember { mutableIntStateOf(R.drawable.avatar_contact) }

    var selectedCountryIso by remember { mutableStateOf("MX") }
    var selectedCountryCode by remember { mutableStateOf("+52") }

    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }

    var nameErrorMessage by remember { mutableStateOf("") }
    var phoneErrorMessage by remember { mutableStateOf("") }
    var emailErrorMessage by remember { mutableStateOf("") }

    val nameRegex = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]{1,50}$")

    LaunchedEffect(contactId) {
        if (isEditing) {
            val contact = viewModel.getContactById(contactId)
            if (contact != null) {
                name = contact.fullName
                phone = contact.phone
                email = contact.email
                photoRes = contact.photoRes
                selectedCountryIso = contact.countryIso
                selectedCountryCode = contact.countryCode
            }
        }
    }

    fun onCountrySelected(country: CountryOption) {
        selectedCountryIso = country.iso
        selectedCountryCode = country.code
        phoneError = false
        phoneErrorMessage = ""
    }

    fun validateAndSave() {
        nameError = false
        phoneError = false
        emailError = false

        nameErrorMessage = ""
        phoneErrorMessage = ""
        emailErrorMessage = ""

        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanEmail = email.trim()

        if (cleanName.isBlank()) {
            nameError = true
            nameErrorMessage = "El nombre es obligatorio"
        } else if (!nameRegex.matches(cleanName)) {
            nameError = true
            nameErrorMessage = "Solo se permiten letras y máximo 50 caracteres"
        }

        if (cleanPhone.isBlank()) {
            phoneError = true
            phoneErrorMessage = "El teléfono es obligatorio"
        } else if (cleanPhone.length != 10) {
            phoneError = true
            phoneErrorMessage = "El teléfono debe contener exactamente 10 dígitos"
        }

        if (cleanEmail.isBlank()) {
            emailError = true
            emailErrorMessage = "El correo electrónico es obligatorio"
        } else if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            emailError = true
            emailErrorMessage = "Ingresa un correo electrónico válido"
        }

        if (!nameError && !phoneError && !emailError) {
            viewModel.saveContact(
                ContactEntity(
                    id = contactId,
                    fullName = cleanName,
                    phone = cleanPhone,
                    email = cleanEmail,
                    photoRes = photoRes,
                    countryIso = selectedCountryIso,
                    countryCode = selectedCountryCode
                )
            )
            navController.popBackStack()
        }
    }

    if (isEditing) {
        EditContactContent(
            navController = navController,
            name = name,
            phone = phone,
            email = email,
            photoRes = photoRes,
            availablePhotos = availablePhotos,
            selectedCountryIso = selectedCountryIso,
            nameError = nameError,
            phoneError = phoneError,
            emailError = emailError,
            nameErrorMessage = nameErrorMessage,
            phoneErrorMessage = phoneErrorMessage,
            emailErrorMessage = emailErrorMessage,
            onNameChange = {
                val filtered = it.filter { char ->
                    char.isLetter() || char.isWhitespace()
                }
                if (filtered.length <= 50) {
                    name = filtered
                    nameError = false
                    nameErrorMessage = ""
                }
            },
            onPhoneChange = {
                val filtered = it.filter { char -> char.isDigit() }
                if (filtered.length <= 10) {
                    phone = filtered
                    phoneError = false
                    phoneErrorMessage = ""
                }
            },
            onEmailChange = {
                email = it
                emailError = false
                emailErrorMessage = ""
            },
            onPhotoSelected = { selectedPhoto ->
                photoRes = selectedPhoto
            },
            onCountrySelected = { country ->
                onCountrySelected(country)
            },
            onSave = { validateAndSave() }
        )
    } else {
        NewContactContent(
            navController = navController,
            name = name,
            phone = phone,
            email = email,
            photoRes = photoRes,
            availablePhotos = availablePhotos,
            selectedCountryIso = selectedCountryIso,
            nameError = nameError,
            phoneError = phoneError,
            emailError = emailError,
            nameErrorMessage = nameErrorMessage,
            phoneErrorMessage = phoneErrorMessage,
            emailErrorMessage = emailErrorMessage,
            onNameChange = {
                val filtered = it.filter { char ->
                    char.isLetter() || char.isWhitespace()
                }
                if (filtered.length <= 50) {
                    name = filtered
                    nameError = false
                    nameErrorMessage = ""
                }
            },
            onPhoneChange = {
                val filtered = it.filter { char -> char.isDigit() }
                if (filtered.length <= 10) {
                    phone = filtered
                    phoneError = false
                    phoneErrorMessage = ""
                }
            },
            onEmailChange = {
                email = it
                emailError = false
                emailErrorMessage = ""
            },
            onPhotoSelected = { selectedPhoto ->
                photoRes = selectedPhoto
            },
            onCountrySelected = { country ->
                onCountrySelected(country)
            },
            onSave = { validateAndSave() }
        )
    }
}

@Composable
private fun EditContactContent(
    navController: NavController,
    name: String,
    phone: String,
    email: String,
    photoRes: Int,
    availablePhotos: List<Int>,
    selectedCountryIso: String,
    nameError: Boolean,
    phoneError: Boolean,
    emailError: Boolean,
    nameErrorMessage: String,
    phoneErrorMessage: String,
    emailErrorMessage: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhotoSelected: (Int) -> Unit,
    onCountrySelected: (CountryOption) -> Unit,
    onSave: () -> Unit
) {
    val headerBlue = Color(0xFF5F74B1)
    val screenBackground = Color(0xFFF6F2F8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(headerBlue)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, top = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        tint = Color.White
                    )
                }

                Text(
                    text = "Editar Contacto",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 72.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = "Foto del contacto",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (name.isBlank()) "Sin nombre" else name,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Selecciona una foto",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E2E2E)
            )

            PhotoSelectorRow(
                photos = availablePhotos,
                selectedPhoto = photoRes,
                onPhotoSelected = onPhotoSelected,
                selectedBorderColor = Color(0xFF5F74B1),
                unselectedBorderColor = Color(0xFFD6D6D6),
                backgroundColor = Color.White
            )

            CountrySelector(
                selectedCountryIso = selectedCountryIso,
                onCountrySelected = onCountrySelected
            )

            EditField(
                label = "Nombre",
                value = name,
                onValueChange = onNameChange,
                leadingIcon = Icons.Default.Person,
                keyboardType = KeyboardType.Text,
                isError = nameError,
                errorMessage = nameErrorMessage
            )

            EditField(
                label = "Correo",
                value = email,
                onValueChange = onEmailChange,
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                isError = emailError,
                errorMessage = emailErrorMessage
            )

            EditField(
                label = "Número local",
                value = phone,
                onValueChange = onPhoneChange,
                leadingIcon = Icons.Default.Phone,
                keyboardType = KeyboardType.Phone,
                isError = phoneError,
                errorMessage = phoneErrorMessage
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = headerBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Actualizar",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewContactContent(
    navController: NavController,
    name: String,
    phone: String,
    email: String,
    photoRes: Int,
    availablePhotos: List<Int>,
    selectedCountryIso: String,
    nameError: Boolean,
    phoneError: Boolean,
    emailError: Boolean,
    nameErrorMessage: String,
    phoneErrorMessage: String,
    emailErrorMessage: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhotoSelected: (Int) -> Unit,
    onCountrySelected: (CountryOption) -> Unit,
    onSave: () -> Unit
) {
    Scaffold(
        containerColor = Color(0xFFF6F2F8),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF6F2F8))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                BackCircleButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.CenterStart)
                )

                Text(
                    text = "Nuevo contacto",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFF1F1F1F),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "Selecciona una foto",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E2E2E)
            )

            Image(
                painter = painterResource(id = photoRes),
                contentDescription = "Foto seleccionada",
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.Crop
            )

            PhotoSelectorRow(
                photos = availablePhotos,
                selectedPhoto = photoRes,
                onPhotoSelected = onPhotoSelected,
                selectedBorderColor = Color(0xFF5B71B0),
                unselectedBorderColor = Color(0xFFE0E0E0),
                backgroundColor = Color.White
            )

            CountrySelector(
                selectedCountryIso = selectedCountryIso,
                onCountrySelected = onCountrySelected
            )

            NewField(
                value = name,
                onValueChange = onNameChange,
                placeholder = "Nombre",
                isError = nameError,
                errorMessage = nameErrorMessage,
                keyboardType = KeyboardType.Text
            )

            NewField(
                value = email,
                onValueChange = onEmailChange,
                placeholder = "Correo electrónico",
                isError = emailError,
                errorMessage = emailErrorMessage,
                keyboardType = KeyboardType.Email
            )

            NewField(
                value = phone,
                onValueChange = onPhoneChange,
                placeholder = "Número local",
                isError = phoneError,
                errorMessage = phoneErrorMessage,
                keyboardType = KeyboardType.Phone
            )

            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Guardar")
            }
        }
    }
}

@Composable
private fun CountrySelector(
    selectedCountryIso: String,
    onCountrySelected: (CountryOption) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "País del teléfono",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF2E2E2E)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            supportedCountries.forEach { country ->
                val isSelected = country.iso == selectedCountryIso

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) Color(0xFF5B71B0) else Color.White,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) Color(0xFF5B71B0) else Color(0xFFDADADA)
                    ),
                    shadowElevation = if (isSelected) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCountrySelected(country) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = country.flag,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = country.label,
                                color = if (isSelected) Color.White else Color(0xFF2E2E2E),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = country.code,
                                color = if (isSelected) Color.White else Color(0xFF6F6F6F)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoSelectorRow(
    photos: List<Int>,
    selectedPhoto: Int,
    onPhotoSelected: (Int) -> Unit,
    selectedBorderColor: Color,
    unselectedBorderColor: Color,
    backgroundColor: Color
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(photos) { photo ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = backgroundColor,
                border = BorderStroke(
                    width = if (photo == selectedPhoto) 3.dp else 1.dp,
                    color = if (photo == selectedPhoto) selectedBorderColor else unselectedBorderColor
                ),
                shadowElevation = 2.dp,
                modifier = Modifier.clickable { onPhotoSelected(photo) }
            ) {
                Image(
                    painter = painterResource(id = photo),
                    contentDescription = "Opción de foto",
                    modifier = Modifier
                        .size(84.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
private fun EditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType,
    isError: Boolean,
    errorMessage: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            color = Color(0xFF707070),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 6.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            isError = isError,
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = label,
                    tint = Color(0xFF5F5F5F)
                )
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color(0xFFB6B6B6),
                focusedBorderColor = Color(0xFF5F74B1),
                errorBorderColor = Color.Red
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun NewField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    errorMessage: String,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        isError = isError,
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Color(0xFF9A9A9A),
            focusedBorderColor = Color(0xFF5B71B0),
            errorBorderColor = Color.Red
        ),
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = {
            if (errorMessage.isNotEmpty()) {
                Text(errorMessage)
            }
        }
    )
}

@Composable
fun BackCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color(0xFFE3E7F2),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Regresar",
                tint = Color(0xFF5B71B0)
            )
        }
    }
}