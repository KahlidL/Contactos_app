package com.cursokotlin.contactos_app.ui.screen.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cursokotlin.contactos_app.navigation.Screen
import com.cursokotlin.contactos_app.ui.components.ContactItem
import com.cursokotlin.contactos_app.viewmodel.ContactViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    navController: NavController,
    viewModel: ContactViewModel
) {
    val contacts by viewModel.contacts.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val alphabet = ('A'..'Z').map { it.toString() } + "#"

    val filteredContacts = remember(contacts, searchQuery) {
        val query = searchQuery.trim().lowercase()

        contacts
            .sortedBy { it.fullName.lowercase() }
            .filter { contact ->
                if (query.isBlank()) {
                    true
                } else {
                    contact.fullName.lowercase().contains(query) ||
                            contact.email.lowercase().contains(query) ||
                            contact.phone.contains(query)
                }
            }
    }

    val groupedContacts = remember(filteredContacts) {
        filteredContacts.groupBy { contact ->
            val firstChar = contact.fullName.firstOrNull()?.uppercaseChar()
            if (firstChar != null && firstChar.isLetter()) {
                firstChar.toString()
            } else {
                "#"
            }
        }.toSortedMap()
    }

    val sectionIndexMap = remember(groupedContacts) {
        val indexMap = mutableMapOf<String, Int>()
        var currentIndex = 0

        groupedContacts.forEach { (letter, sectionContacts) ->
            indexMap[letter] = currentIndex
            currentIndex += 1 + sectionContacts.size
        }

        indexMap
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFF7F5FA),
            Color(0xFFF1EEF5),
            Color(0xFFE9E6EE)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Contactos",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D2D2D)
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.Form.createRoute()) },
                containerColor = Color(0xFF5B71B0),
                contentColor = Color.White,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
            ) {
                Text(
                    text = "+",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 48.dp, top = 10.dp, bottom = 6.dp),
                    placeholder = {
                        Text("Buscar contacto")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = Color(0xFF7A7A7A)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = Color(0xFF7A7A7A),
                                modifier = Modifier.clickable {
                                    searchQuery = ""
                                }
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFD6D6D6),
                        focusedBorderColor = Color(0xFF5B71B0)
                    )
                )

                if (filteredContacts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se encontraron contactos",
                            color = Color(0xFF7A7A7A),
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 14.dp,
                            end = 48.dp,
                            top = 6.dp,
                            bottom = 90.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        groupedContacts.forEach { (letter, sectionContacts) ->
                            item(key = "header_$letter") {
                                LetterHeader(letter = letter)
                            }

                            items(
                                items = sectionContacts,
                                key = { it.id }
                            ) { contact ->
                                ContactItem(
                                    contact = contact,
                                    onClick = {
                                        navController.navigate(Screen.Detail.createRoute(contact.id))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            AlphabetSideBar(
                letters = alphabet,
                availableLetters = sectionIndexMap.keys,
                onLetterClick = { selectedLetter ->
                    val targetIndex = sectionIndexMap[selectedLetter]
                    if (targetIndex != null) {
                        scope.launch {
                            listState.animateScrollToItem(targetIndex)
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
        }
    }
}

@Composable
fun LetterHeader(letter: String) {
    Surface(
        color = Color(0xFFDCE3F6),
        shape = CircleShape
    )
    {
        Box(
            modifier = Modifier.size(34.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = letter,
                color = Color(0xFF6177B7),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AlphabetSideBar(
    letters: List<String>,
    availableLetters: Set<String>,
    onLetterClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            val enabled = availableLetters.contains(letter)

            Text(
                text = letter,
                color = if (enabled) Color(0xFF4EA1FF) else Color(0xFFBFC7D8),
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(vertical = 1.dp)
                    .clickable(enabled = enabled) {
                        onLetterClick(letter)
                    }
            )
        }
    }
}