package com.example.sh_controller.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSwitcher(
    availableProfiles: List<String>,
    currentProfileName: String,
    onProfileSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text("Select Profile", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            availableProfiles.forEach { profile ->
                ListItem(
                    headlineContent = { Text(profile) },
                    trailingContent = { 
                        if (profile == currentProfileName) {
                            Icon(Icons.Default.Check, contentDescription = null)
                        } 
                    },
                    modifier = Modifier.clickable { 
                        onProfileSelected(profile)
                        onDismiss()
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
