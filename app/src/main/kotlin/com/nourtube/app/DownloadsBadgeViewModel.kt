package com.nourtube.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.nourtube.app.feature.downloads.DownloadRegistry
import com.nourtube.app.feature.downloads.ytdlp.LinkJobStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.UUID
import javax.inject.Inject

/**
 * NourTube 5: live download counts for the Library tab badge and the top-bar downloads shortcut.
 *
 * Joins the same two sources of truth as the Download Manager screen — the persistent
 * [DownloadRegistry] (every download ever started) with each job's live WorkManager state, plus
 * [LinkJobStore] for the paused flag only link downloads carry — and reduces them to one
 * [NavBadge]. A registry entry whose WorkInfo has been pruned counts as finished (WorkManager
 * only prunes finished work; the Download Manager treats null the same way), and a cancelled job
 * is not a failure when it was deliberately paused.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DownloadsBadgeViewModel @Inject constructor(
    @ApplicationContext context: Context,
    registry: DownloadRegistry,
    jobs: LinkJobStore,
) : ViewModel() {

    private val workManager = WorkManager.getInstance(context)

    val badge: StateFlow<NavBadge> = registry.entries.flatMapLatest { entries ->
        if (entries.isEmpty()) {
            flowOf(NavBadge())
        } else {
            combine(
                combine(
                    entries.map { entry ->
                        val id = runCatching { UUID.fromString(entry.workId) }.getOrNull() ?: UUID(0L, 0L)
                        workManager.getWorkInfoByIdFlow(id).map { info -> entry to info }
                    },
                ) { it.toList() },
                jobs.jobs,
            ) { rows, jobMap ->
                val byWorkId = jobMap.values.associateBy { it.workId }
                var running = 0
                var paused = 0
                var failed = 0
                rows.forEach { (entry, info) ->
                    val job = byWorkId[entry.workId]
                    when {
                        job?.paused == true -> paused++
                        info == null -> Unit // pruned == finished
                        info.state == WorkInfo.State.RUNNING ||
                            info.state == WorkInfo.State.ENQUEUED ||
                            info.state == WorkInfo.State.BLOCKED -> running++
                        info.state == WorkInfo.State.FAILED -> failed++
                        else -> Unit // SUCCEEDED / CANCELLED (not paused) don't badge
                    }
                }
                NavBadge(running = running, paused = paused, failed = failed)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NavBadge())
}
