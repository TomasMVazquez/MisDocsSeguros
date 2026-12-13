package com.applications.toms.misdocsseguros.migration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.applications.toms.misdocsseguros.core.data.migration.DatabaseMigrationResult
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import java.io.File
import com.applications.toms.misdocsseguros.core.security.migration.MigrateEncryptionUseCase
import com.applications.toms.misdocsseguros.core.security.migration.MigrationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/**
 * Blocks the app until the database (HU-27) and the documents saved before HU-26 are encrypted: the
 * library would otherwise open a plain database, and the list and viewer point at `.enc` files that
 * don't exist yet.
 */
/**
 * One migration at a time for the whole process: a rotation recreates the Activity while the first run
 * is still on its IO thread, and two runs would race on the same `.enc.part` files.
 */
private val migrationLock = Mutex()

@Composable
fun EncryptionMigrationGate(
    migrate: MigrateEncryptionUseCase,
    migrateDatabase: () -> DatabaseMigrationResult,
    content: @Composable () -> Unit,
) {
    val cacheDir = LocalContext.current.cacheDir
    var attempt by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<MigrationResult?>(null) }
    val progress = remember { MutableStateFlow(0 to 0) }
    val progressValue by progress.collectAsState()

    LaunchedEffect(attempt) {
        result = null
        // Blocking file work leaves the main thread; progress comes back through the flow.
        result = withContext(Dispatchers.IO) {
            migrationLock.withLock {
                // Decrypted PDFs left by a viewer that was killed before it closed.
                File(cacheDir, "viewer").deleteRecursively()
                when (migrateDatabase()) {
                    DatabaseMigrationResult.NotEnoughSpace -> MigrationResult.NotEnoughSpace
                    DatabaseMigrationResult.Interrupted -> MigrationResult.Interrupted(migrated = 0)
                    DatabaseMigrationResult.Migrated, DatabaseMigrationResult.AlreadyEncrypted ->
                        migrate { d, t -> progress.value = d to t }
                }
            }
        }
    }

    when (result) {
        null -> Progress(done = progressValue.first, total = progressValue.second)
        is MigrationResult.Done -> content()
        is MigrationResult.NotEnoughSpace -> Failure(
            message = stringResource(CoreUiR.string.encryption_migration_no_space),
            onRetry = { attempt++ },
        )
        is MigrationResult.Interrupted -> Failure(
            message = stringResource(CoreUiR.string.encryption_migration_failed),
            onRetry = { attempt++ },
        )
    }
}

@Composable
private fun Progress(done: Int, total: Int) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MaterialTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Text(
            text = stringResource(CoreUiR.string.encryption_migration_title),
            modifier = Modifier.padding(top = MaterialTheme.spacing.large),
        )
        Text(text = stringResource(CoreUiR.string.encryption_migration_progress, done, total))
    }
}

@Composable
private fun Failure(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(MaterialTheme.spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = message)
        Button(onClick = onRetry, modifier = Modifier.padding(top = MaterialTheme.spacing.large)) {
            Text(text = stringResource(CoreUiR.string.encryption_migration_retry))
        }
    }
}
