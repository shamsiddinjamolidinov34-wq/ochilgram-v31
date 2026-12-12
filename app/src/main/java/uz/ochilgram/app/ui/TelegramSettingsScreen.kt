package uz.ochilgram.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.drinkless.tdlib.TdApi
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import uz.ochilgram.app.tdlib.TelegramManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramSettingsScreen(
    me: TdApi.User?,
    storageBytes: Long,
    accounts: List<TelegramManager.AccountInfo>,
    activeSlot: String,
    onUpdateName: (String, String) -> Unit,
    onUpdateBioUsername: (String, String, (String) -> Unit) -> Unit,
    onClearCache: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onAddAccount: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onSyncContacts: ((String) -> Unit) -> Unit,
    onLogOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var contactsStatus by remember { mutableStateOf<String?>(null) }
    val contactsPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSyncContacts { msg -> contactsStatus = msg }
        } else {
            contactsStatus = "Kontaktlarga ruxsat berilmadi"
        }
    }
    var firstName by remember(me) { mutableStateOf(me?.firstName ?: "") }
    var lastName by remember(me) { mutableStateOf(me?.lastName ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Telegram sozlamalari") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenAccessibility,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Maxsus qulayliklar (TalkBack sozlamalari)")
            }
            OutlinedButton(
                onClick = {
                    val hasPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_CONTACTS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) {
                        onSyncContacts { msg -> contactsStatus = msg }
                    } else {
                        contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Qurilma kontaktlarini sinxronlash")
            }
            contactsStatus?.let { st ->
                Text(st, color = MaterialTheme.colorScheme.primary)
            }

            HorizontalDivider()
            Text("Hisoblar (${accounts.size} / 10)", style = MaterialTheme.typography.titleMedium)
            accounts.forEach { acc ->
                val isCurrent = acc.slotId == activeSlot
                if (isCurrent) {
                    Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                        Text("${acc.label} — faol")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            onSwitchAccount(acc.slotId)
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${acc.label} — o‘tish")
                    }
                }
            }
            if (accounts.size < 10) {
                OutlinedButton(
                    onClick = {
                        onAddAccount()
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Yangi hisob (akkaunt) qo‘shish")
                }
            }

            HorizontalDivider()
            Text("Profil ma’lumotlari", style = MaterialTheme.typography.titleMedium)
            if (me != null) {
                Text("Telefon: +${me.phoneNumber}")
                val uname = me.usernames?.editableUsername
                if (!uname.isNullOrBlank()) {
                    Text("Foydalanuvchi nomi: @$uname")
                }
            }
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Ism") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Familiya") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onUpdateName(firstName, lastName) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ismni saqlash")
            }

            var bioInput by remember(me?.id) { mutableStateOf("") }
            var usernameInput by remember(me?.id) { mutableStateOf(me?.usernames?.editableUsername ?: "") }
            var profileExtraStatus by remember { mutableStateOf<String?>(null) }
            OutlinedTextField(
                value = usernameInput,
                onValueChange = { usernameInput = it },
                label = { Text("Username (@siz)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("Bio (o‘zingiz haqingizda)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedButton(
                onClick = { onUpdateBioUsername(bioInput, usernameInput) { profileExtraStatus = it } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Bio va Username ni saqlash")
            }
            profileExtraStatus?.let { st ->
                Text(st, style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider()
            Text("Xotira va kesh", style = MaterialTheme.typography.titleMedium)
            val mb = storageBytes / (1024.0 * 1024.0)
            Text("Band qilingan xotira: ${"%.1f".format(mb)} MB")
            OutlinedButton(
                onClick = onClearCache,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Keshni tozalash")
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    onLogOut()
                    onBack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Joriy hisobdan chiqish")
            }
        }
    }
}
