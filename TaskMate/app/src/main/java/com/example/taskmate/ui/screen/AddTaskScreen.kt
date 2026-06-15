package com.example.taskmate.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.taskmate.model.Priority
import com.example.taskmate.model.TaskStatus
import com.example.taskmate.ui.components.CustomTextField
import com.example.taskmate.ui.components.DeadlineField
import com.example.taskmate.ui.components.LabeledDropdown
import com.example.taskmate.ui.components.LoadingDialog
import com.example.taskmate.viewmodel.AuthViewModel
import com.example.taskmate.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    taskViewModel: TaskViewModel
) {
    val uiState by taskViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var title by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var deadline by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf(Priority.SEDANG) }
    var status by rememberSaveable { mutableStateOf(TaskStatus.BELUM_DIKERJAKAN) }
    var submitted by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.operationSuccess) {
        if (uiState.operationSuccess) {
            taskViewModel.consumeOperationSuccess()
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            taskViewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Tugas") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CustomTextField(
                value = title,
                onValueChange = { title = it },
                label = "Judul Tugas",
                leadingIcon = Icons.Filled.Title,
                isError = submitted && title.isBlank(),
                errorMessage = "Judul tidak boleh kosong"
            )
            CustomTextField(
                value = subject,
                onValueChange = { subject = it },
                label = "Mata Kuliah",
                leadingIcon = Icons.Filled.MenuBook,
                isError = submitted && subject.isBlank(),
                errorMessage = "Mata kuliah tidak boleh kosong"
            )
            CustomTextField(
                value = description,
                onValueChange = { description = it },
                label = "Deskripsi (opsional)",
                singleLine = false,
                minLines = 3
            )
            DeadlineField(
                value = deadline,
                onValueChange = { deadline = it },
                isError = submitted && deadline.isBlank()
            )
            LabeledDropdown(
                label = "Prioritas",
                options = Priority.ALL,
                selected = priority,
                onSelected = { priority = it }
            )
            LabeledDropdown(
                label = "Status",
                options = TaskStatus.ALL,
                selected = status,
                onSelected = { status = it }
            )

            Button(
                onClick = {
                    submitted = true
                    val userId = authViewModel.currentUserId()
                    if (userId == null) {
                        navController.popBackStack()
                    } else {
                        taskViewModel.addTask(
                            userId = userId,
                            title = title,
                            subject = subject,
                            description = description,
                            deadline = deadline,
                            priority = priority,
                            status = status
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Simpan Tugas", modifier = Modifier.padding(vertical = 4.dp))
            }
        }
    }

    if (uiState.isLoading) {
        LoadingDialog(message = "Menyimpan...")
    }
}
