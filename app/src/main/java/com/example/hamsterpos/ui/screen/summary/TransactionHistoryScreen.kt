// Path: app/src/main/java/com/example/hamsterpos/ui/screen/summary/TransactionHistoryScreen.kt
package com.example.hamsterpos.ui.screen.summary

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.hamsterpos.R
import com.example.hamsterpos.ui.AppViewModelProvider
import com.example.hamsterpos.ui.Formats
import com.example.hamsterpos.ui.LoadState
import com.example.hamsterpos.ui.components.EmptyStateView
import com.example.hamsterpos.ui.components.ErrorStateView
import com.example.hamsterpos.ui.components.LoadingStateView
import com.example.hamsterpos.ui.screen.main.MainScreenTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    navController: NavController,
    viewModel: TransactionHistoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val transactionsState by viewModel.allTransactions.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val fileSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    coroutineScope.launch {
                        try {
                            val content = viewModel.generateCsvContent()
                            withContext(Dispatchers.IO) {
                                val outputStream = context.contentResolver.openOutputStream(uri)
                                    ?: throw IOException(context.getString(R.string.history_export_open_failed))
                                outputStream.use { stream ->
                                    stream.write(content.toByteArray(Charsets.UTF_8))
                                }
                            }
                            Toast.makeText(context, context.getString(R.string.history_export_success), Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                context.getString(
                                    R.string.history_export_failed,
                                    e.message ?: context.getString(R.string.common_generic_error)
                                ),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.history_title)) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, stringResource(R.string.common_back))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "text/csv"
                            val timestamp = Formats.exportTimestamp()
                            putExtra(Intent.EXTRA_TITLE, "hamster_pos_export_$timestamp.csv")
                        }
                        fileSaverLauncher.launch(intent)
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.history_export_cd))
                    }
                }
            )
        }
    ) { paddingValues ->
        when (val state = transactionsState) {
            LoadState.Loading -> LoadingStateView(Modifier.padding(paddingValues))
            LoadState.Error -> ErrorStateView(Modifier.padding(paddingValues))
            is LoadState.Ready -> if (state.data.isEmpty()) {
                EmptyStateView(
                    message = stringResource(R.string.history_empty),
                    modifier = Modifier.padding(paddingValues)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 8.dp)
                ) {
                    items(state.data, key = { it.id }) { transaction ->
                        TransactionHistoryItem(
                            transaction = transaction,
                            onClick = {
                                // [CRITICAL FIX] แก้ไขวิธีการสร้าง Route ให้ถูกต้อง
                                // โดยการแทนที่ placeholder ด้วย ID จริงๆ
                                val route = MainScreenTab.TransactionDetail.route.replace(
                                    "{transactionId}",
                                    transaction.id.toString()
                                )
                                navController.navigate(route)
                            }
                        )
                    }
                }
            }
        }
    }
}
