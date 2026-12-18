package com.mpaitier.parcoeur.features.changelog.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpaitier.parcoeur.R
import com.mpaitier.parcoeur.features.changelog.domain.entities.ChangelogRelease
import com.mpaitier.parcoeur.features.changelog.presentation.viewmodels.ChangelogViewModel
import com.mpaitier.parcoeur.shared.components.markdown.MarkdownText
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private const val HALF_TURN = 180f

// What each version of the app changed, newest first. The installed version
// is marked and open; the others open with a tap on their title.
@Composable
fun ChangelogTab(viewModel: ChangelogViewModel = viewModel(factory = ChangelogViewModel.Factory)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val releases = state.releases

    // Same margins as the titles of the settings
    Column(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.changelog_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        when {
            releases == null -> Unit

            state.failed || releases.isEmpty() -> Text(
                text = stringResource(R.string.changelog_unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )

            else -> {
                // The installed version opens first, or the newest when it is not in the list
                val openFirst = releases.firstOrNull { it.version == state.installedVersion } ?: releases.first()
                releases.forEachIndexed { index, release ->
                    if (index > 0) HorizontalDivider()
                    ReleaseSection(
                        release = release,
                        installed = release.version == state.installedVersion,
                        openAtFirst = release == openFirst
                    )
                }
            }
        }
    }
}

@Composable
private fun ReleaseSection(release: ChangelogRelease, installed: Boolean, openAtFirst: Boolean) {
    var open by rememberSaveable(release.version) { mutableStateOf(openAtFirst) }
    val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.changelog_toggle)) {
                    open = !open
                }
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (release.isUnreleased) {
                        stringResource(R.string.changelog_next_version)
                    } else {
                        stringResource(R.string.changelog_version, release.version)
                    },
                    style = MaterialTheme.typography.titleSmall
                )
                release.date?.let { date ->
                    Text(
                        text = date.format(formatter),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (installed) InstalledBadge()
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(if (open) HALF_TURN else 0f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AnimatedVisibility(visible = open) {
            MarkdownText(markdown = release.body, modifier = Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
private fun InstalledBadge() {
    Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            text = stringResource(R.string.changelog_installed),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
