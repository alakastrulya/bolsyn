package com.example.myapplication3

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppViewModel : ViewModel() {

    private var personDao: PersonDao? = null
    private var taskDao: TaskDao? = null

    private val _persons = MutableStateFlow<List<Person>>(emptyList())
    val persons: StateFlow<List<Person>> = _persons.asStateFlow()

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    suspend fun init(context: Context) {
        if (personDao == null) {
            val db = DatabaseHelper.getDatabase(context)
            personDao = db.personDao()
            taskDao = db.taskDao()

            observePersons()
            observeTasks()
            insertMockDataIfEmpty()
        }
    }

    private fun observePersons() {
        personDao?.getAll()
            ?.flowOn(Dispatchers.IO)
            ?.distinctUntilChanged()
            ?.onEach { _persons.value = it }
            ?.launchIn(viewModelScope)
    }

    private fun observeTasks() {
        taskDao?.getAll()
            ?.flowOn(Dispatchers.IO)
            ?.distinctUntilChanged()
            ?.onEach { _tasks.value = it }
            ?.launchIn(viewModelScope)
    }

    fun addPerson(person: Person) = viewModelScope.launch(Dispatchers.IO) {
        personDao?.insert(person)
    }

    fun updatePerson(person: Person) = viewModelScope.launch(Dispatchers.IO) {
        personDao?.update(person)
    }

    fun deletePerson(person: Person) = viewModelScope.launch(Dispatchers.IO) {
        personDao?.delete(person)
    }

    suspend fun getPersonById(id: Long): Person? = withContext(Dispatchers.IO) {
        personDao?.getById(id)
    }

    fun addTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        taskDao?.insert(task)
    }

    fun updateTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        taskDao?.update(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch(Dispatchers.IO) {
        taskDao?.delete(task)
    }

    private fun insertMockDataIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            // Persons
            if (personDao?.getAll()?.firstOrNull().isNullOrEmpty()) {
                val mockPersons = listOf(
                    Person(name = "Aisha Akhmetova", phone = "+7 (788) 789-45-67", email = "aisha@gmail.com", description = "Любит путешествия, кофе и книги!"),
                    Person(name = "Baska Adam", phone = "+7 (702) 987-65-43", email = "baska@gmail.com", description = "Программист, фанат футбола"),
                    Person(name = "Maria Magdalena", phone = "+7 (747) 555-11-22", email = "maria@gmail.com", description = "Учительница английского"),
                    Person(name = "Shamshy Kaldayakov", phone = "+7 (705) 333-77-88", email = "shamshy@gmail.com", description = "Фотограф"),
                    Person(name = "Makeba Magripa", phone = "+7 (778) 777-22-11", email = "makeba@gmail.com", description = "Увлекается йогой и готовкой")
                )
                mockPersons.forEach { personDao?.insert(it) }
            }

            // Tasks
            if (taskDao?.getAll()?.firstOrNull().isNullOrEmpty()) {
                val now = System.currentTimeMillis()
                val mockTasks = listOf(
                    Task(name = "Купить молоко", description = "dddvddddvd", dueDate = now + 86_400_000L),
                    Task(name = "Позвонить маме", dueDate = now + 172_800_000L),
                    Task(name = "Сдать проект", description = "До 1 декабря", dueDate = now + 7 * 86_400_000L)
                )
                mockTasks.forEach { taskDao?.insert(it) }
            }
        }
    }
}