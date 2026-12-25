package com.example.hamsterpos.ui.screen.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.hamsterpos.data.model.Expense
import com.example.hamsterpos.ui.AppViewModelProvider
import com.example.hamsterpos.ui.LoadState
import com.example.hamsterpos.ui.components.ConfirmDialog
import com.example.hamsterpos.ui.components.EmptyStateView
import com.example.hamsterpos.ui.components.ErrorStateView
import com.example.hamsterpos.ui.components.LoadingStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    navController: NavController,
    viewModel: ExpenseViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val expensesState by viewModel.allExpenses.collectAsState()
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("บันทึกรายจ่าย") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, "Add Expense")
            }
        }
    ) { paddingValues ->
        when (val state = expensesState) {
            LoadState.Loading -> LoadingStateView(Modifier.padding(paddingValues))
            LoadState.Error -> ErrorStateView(Modifier.padding(paddingValues))
            is LoadState.Ready -> if (state.data.isEmpty()) {
                EmptyStateView(
                    message = "ยังไม่มีรายจ่าย\nกดปุ่ม + เพื่อบันทึกรายจ่ายแรก",
                    modifier = Modifier.padding(paddingValues)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 8.dp)
                ) {
                    items(state.data, key = { it.id }) { expense ->
                        ExpenseListItem(
                            expense = expense,
                            onDelete = { expenseToDelete = expense },
                            onClick = {
                                navController.navigate("expense_detail/${expense.id}")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddExpenseDialog(
            onDismiss = { showDialog = false },
            onConfirm = { description, amount ->
                viewModel.addExpense(description, amount)
                showDialog = false
            }
        )
    }

    expenseToDelete?.let { expense ->
        ConfirmDialog(
            title = "ลบรายจ่าย",
            message = "ต้องการลบรายจ่าย \"${expense.description}\" ใช่หรือไม่?",
            confirmText = "ลบ",
            onConfirm = {
                viewModel.deleteExpense(expense)
                expenseToDelete = null
            },
            onDismiss = { expenseToDelete = null }
        )
    }
}
