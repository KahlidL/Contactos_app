package com.cursokotlin.contactos_app.ui.screen.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.cursokotlin.contactos_app.data.local.ContactEntity
import com.cursokotlin.contactos_app.navigation.Screen
import com.cursokotlin.contactos_app.viewmodel.ContactViewModel

private fun getFlagFromIso(iso: String): String {
    return when (iso) {
        "MX" -> "🇲🇽"
        "US" -> "🇺🇸"
        else -> "🌍"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    navController: NavController,
    viewModel: ContactViewModel,
    contactId: Int
) {
    val context = LocalContext.current
    var contact by remember { mutableStateOf<ContactEntity?>(null) }
    var showDeleteSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(contactId) {
        contact = viewModel.getContactById(contactId)
    }

    val headerBlue = Color(0xFF6177B7)
    val screenBackground = Color(0xFFF6F2F8)
    val circleButtonColor = Color(0xFFDCE1EF)
    val iconTint = Color(0xFF5E73B2)
    val titleColor = Color(0xFF5F5F5F)
    val valueColor = Color(0xFF1E1E1E)

    if (contact == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(screenBackground),
            contentAlignment = Alignment.Center
        ) {
            Text("Contacto no encontrado")
        }
        return
    }

    val currentContact = contact!!
    val countryFlag = getFlagFromIso(currentContact.countryIso)
    val fullPhone = "${currentContact.countryCode} ${currentContact.phone}"
    val dialPhone = "${currentContact.countryCode}${currentContact.phone}"

    if (showDeleteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDeleteSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "¿Eliminar este contacto?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E1E1E)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Esta acción eliminará a ${currentContact.fullName} de tu lista de contactos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D6D6D)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.deleteContact(currentContact)
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC62828),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Sí, eliminar")
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = { showDeleteSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Cancelar",
                        color = Color(0xFF6177B7),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(headerBlue)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                TopCircleButton(
                    icon = Icons.Default.ArrowBack,
                    onClick = { navController.popBackStack() },
                    contentDescription = "Regresar"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TopCircleButton(
                        icon = Icons.Default.Edit,
                        onClick = {
                            navController.navigate(Screen.Form.createRoute(contactId))
                        },
                        contentDescription = "Editar"
                    )

                    TopCircleButton(
                        icon = Icons.Default.Delete,
                        onClick = { showDeleteSheet = true },
                        contentDescription = "Eliminar"
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = currentContact.photoRes),
                    contentDescription = "Foto del contacto",
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = currentContact.fullName,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$countryFlag ${currentContact.countryCode}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActionCircleButton(
                icon = Icons.Default.Phone,
                label = "Llamar",
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$dialPhone")
                    }
                    context.startActivity(intent)
                },
                containerColor = circleButtonColor,
                iconTint = iconTint
            )

            Spacer(modifier = Modifier.width(28.dp))

            ActionCircleButton(
                icon = Icons.Default.Email,
                label = "Correo",
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:${currentContact.email}")
                    }
                    context.startActivity(intent)
                },
                containerColor = circleButtonColor,
                iconTint = iconTint
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                InfoRow(
                    icon = Icons.Default.Email,
                    title = "Correo Electrónico",
                    value = currentContact.email,
                    iconTint = iconTint,
                    titleColor = titleColor,
                    valueColor = valueColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                HorizontalDivider(
                    color = Color(0xFFE7E3E9),
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                InfoRow(
                    icon = Icons.Default.Phone,
                    title = "Teléfono",
                    value = fullPhone,
                    iconTint = iconTint,
                    titleColor = titleColor,
                    valueColor = valueColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                HorizontalDivider(
                    color = Color(0xFFE7E3E9),
                    thickness = 1.dp
                )

                Spacer(modifier = Modifier.height(14.dp))

                InfoRow(
                    icon = Icons.Default.Phone,
                    title = "País",
                    value = "$countryFlag ${currentContact.countryIso}",
                    iconTint = iconTint,
                    titleColor = titleColor,
                    valueColor = valueColor
                )
            }
        }
    }
}

@Composable
fun TopCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    contentDescription: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xFFE4E8F2),
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.size(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color(0xFF566AA6),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ActionCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    containerColor: Color,
    iconTint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            shadowElevation = 2.dp
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9A9A9A)
        )
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    iconTint: Color,
    titleColor: Color,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier
                .padding(top = 4.dp)
                .size(18.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = titleColor,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = valueColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}