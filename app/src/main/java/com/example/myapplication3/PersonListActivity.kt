package com.example.myapplication3

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.myapplication3.ui.theme.MyApplication3Theme

class PersonListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplication3Theme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController)
            }
        }
    }
}

@Composable
fun PersonListScreen(
    viewModel: AppViewModel = viewModel(),
    onPersonClick: (Long) -> Unit
) {
    val context = LocalContext.current
    val persons by viewModel.persons.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.init(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(top = 48.dp, start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.contact_list),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            IconButton(
                onClick = { onPersonClick(0L) }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_contact),
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        if (persons.isEmpty()) {
            Text(
                stringResource(R.string.loading),
                color = Color.White,
                fontSize = 18.sp
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(persons) { person ->
                    ContactCard(
                        person = person,
                        onClick = { onPersonClick(person.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ContactCard(person: Person, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick,
                indication = ripple(color = Color(0xFF6200EE)),
                interactionSource = remember { MutableInteractionSource() }

            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6200EE)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = person.name.first().uppercaseChar().toString(),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = person.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = person.phone,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

fun getMockPersons(): List<Person> {
    return listOf(
        Person(
            id = 1,
            name = "Aisha Akhmetova",
            phone = "+7 (788) 789-45-67",
            email = "aisha@gmail.com",
            description = "Любит путешествия, кофе и книги!"
        ),
        Person(
            id = 2,
            name = "Baska Adam",
            phone = "+7 (702) 987-65-43",
            email = "baska@gmail.com",
            description = "Программист, фанат футбола"
        ),
        Person(
            id = 3,
            name = "Maria Magdalena",
            phone = "+7 (747) 555-11-22",
            email = "maria@gmail.com",
            description = "Учительница английского"
        ),
        Person(
            id = 4,
            name = "Shamshy Kaldayakov",
            phone = "+7 (705) 333-77-88",
            email = "shamshy@gmail.com",
            description = "Фотограф"
        ),
        Person(
            id = 5,
            name = "Makeba Magripa",
            phone = "+7 (778) 777-22-11",
            email = "makeba@gmail.com",
            description = "Увлекается йогой и готовкой"
        )
    )
}