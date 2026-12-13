
package com.example.mytripchecklist

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class TripItem(
    val name: String,
    val checked: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TripChecklistApp()
        }
    }
}

@Composable
fun TripChecklistApp() {

    val context = LocalContext.current

    val items = remember {
        mutableStateListOf<TripItem>().apply {
            addAll(loadItems(context))
        }
    }

    var newItem by remember { mutableStateOf("") }
    var showConfirmation by remember { mutableStateOf(false) }

    val checkedCount = items.count { it.checked }
    val uncheckedItems = items.filter { !it.checked }

    fun saveItems() {
        val json = JSONArray()

        items.forEach { item ->
            json.put(JSONObject().apply {
                put("name", item.name)
                put("checked", item.checked)
            })
        }

        context.getSharedPreferences(
            "TripChecklist",
            Context.MODE_PRIVATE
        ).edit().putString("items", json.toString()).apply()
    }

    MaterialTheme {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {

                Text(
                    "🧳 My Trip Checklist",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(Modifier.height(8.dp))

                Text("യാത്രയ്ക്ക് പോകുന്നതിന് മുമ്പ് എല്ലാം പരിശോധിക്കൂ!")

                Spacer(Modifier.height(22.dp))

                Text(
                    "My Things / എന്റെ സാധനങ്ങൾ",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "$checkedCount / ${items.size} Taken | എടുത്തു",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = {
                        if (items.isEmpty()) 0f
                        else checkedCount.toFloat() / items.size
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                items.forEachIndexed { index, item ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = item.checked,
                            onCheckedChange = { checked ->
                                items[index] = item.copy(checked = checked)
                                saveItems()
                            }
                        )

                        Text(
                            item.name,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                items.removeAt(index)
                                saveItems()
                            }
                        ) {
                            Text("Delete / നീക്കം")
                        }
                    }

                    HorizontalDivider()
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    "Add New Item / പുതിയ സാധനം ചേർക്കുക",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = newItem,
                    onValueChange = { newItem = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Item name / സാധനത്തിന്റെ പേര്")
                    },
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        val name = newItem.trim()

                        if (name.isNotEmpty()) {
                            items.add(TripItem(name))
                            newItem = ""
                            saveItems()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Item / ചേർക്കുക")
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (uncheckedItems.isNotEmpty()) {
                            showConfirmation = true
                        } else {
                            Toast.makeText(
                                context,
                                "All items checked! എല്ലാ സാധനങ്ങളും എടുത്തു!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Finish Trip Checklist / പൂർത്തിയാക്കുക")
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    "Your checklist is saved automatically.",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "നിങ്ങളുടെ Checklist സ്വയം Save ചെയ്യപ്പെടും.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (showConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
            },

            title = {
                Text("Items Not Taken / എടുക്കാത്ത സാധനങ്ങൾ")
            },

            text = {
                Column {
                    Text("Are you sure you are not taking these items?")
                    Text("ഈ സാധനങ്ങൾ എടുക്കാതെയാണോ യാത്ര?")

                    Spacer(Modifier.height(10.dp))

                    uncheckedItems.forEach {
                        Text("• ${it.name}")
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false

                        Toast.makeText(
                            context,
                            "Confirmed / സ്ഥിരീകരിച്ചു",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Text("Yes, Continue / അതെ")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text("Go Back / തിരികെ")
                }
            }
        )
    }
}

private fun loadItems(context: Context): List<TripItem> {

    val saved = context.getSharedPreferences(
        "TripChecklist",
        Context.MODE_PRIVATE
    ).getString("items", null)

    if (saved == null) {
        return listOf(
            TripItem("Mobile Phone / മൊബൈൽ ഫോൺ"),
            TripItem("Charger / ചാർജർ"),
            TripItem("Wallet / പേഴ്സ്"),
            TripItem("Driving Licence / ഡ്രൈവിംഗ് ലൈസൻസ്"),
            TripItem("Power Bank / പവർ ബാങ്ക്"),
            TripItem("Clothes / വസ്ത്രങ്ങൾ"),
            TripItem("Toothbrush / ടൂത്ത് ബ്രഷ്"),
            TripItem("Headphones / ഹെഡ്ഫോൺ"),
            TripItem("Keys / താക്കോൽ"),
            TripItem("Medicines / മരുന്നുകൾ")
        )
    }

    return try {
        val array = JSONArray(saved)

        (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)

            TripItem(
                obj.getString("name"),
                obj.getBoolean("checked")
            )
        }

    } catch (e: Exception) {
        emptyList()
    }
}
