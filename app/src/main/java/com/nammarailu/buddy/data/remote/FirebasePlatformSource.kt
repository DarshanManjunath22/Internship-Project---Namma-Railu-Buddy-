package com.nammarailu.buddy.data.remote

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import com.nammarailu.buddy.data.model.CrowdLevel
import com.nammarailu.buddy.data.model.CrowdReport
import com.nammarailu.buddy.data.model.PlatformInfo
import com.nammarailu.buddy.data.model.PlatformPing
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Thin wrapper around Firebase RTDB for platform_info / platform_pings.
 * Safe to instantiate even without google-services.json — calls will simply fail at runtime.
 */
class FirebasePlatformSource {

    private val db by lazy { FirebaseDatabase.getInstance() }

    fun observePlatformInfo(stationCode: String): Flow<List<PlatformInfo>> = callbackFlow {
        val path = "platform_info/$stationCode"
        val ref = db.getReference("platform_info").child(stationCode)
        Log.d(TAG, "observePlatformInfo: attaching listener at /$path")

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d(
                    TAG,
                    "onDataChange: exists=${snapshot.exists()} childCount=${snapshot.childrenCount} path=/$path"
                )
                val items = snapshot.children.mapNotNull { child ->
                    try {
                        val info = child.getValue(PlatformInfo::class.java)
                        Log.d(TAG, "  child key=${child.key} -> $info")
                        info?.copy(trainNumber = child.key ?: info.trainNumber)
                    } catch (t: Throwable) {
                        Log.e(TAG, "  failed to parse child ${child.key}: raw=${child.value}", t)
                        null
                    }
                }
                Log.d(TAG, "onDataChange: emitting ${items.size} items")
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "onCancelled at /$path: ${error.message}", error.toException())
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose {
            Log.d(TAG, "observePlatformInfo: detaching listener at /$path")
            ref.removeEventListener(listener)
        }
    }

    companion object { private const val TAG = "FirebasePlatformSrc" }

    /**
     * Live stream of every aggregated crowd report under /crowd_reports.
     * Emits a Map<trainNumber, CrowdReport> on every change so the UI can re-render
     * any visible card whose train_number is keyed in the map.
     */
    fun observeAllCrowdReports(): Flow<Map<String, CrowdReport>> = callbackFlow {
        val ref = db.getReference("crowd_reports")
        Log.d(TAG, "observeAllCrowdReports: attaching listener at /crowd_reports")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val map = snapshot.children.mapNotNull { c ->
                    val key = c.key ?: return@mapNotNull null
                    val report = try {
                        c.getValue(CrowdReport::class.java)
                    } catch (t: Throwable) {
                        Log.e(TAG, "  failed to parse crowd_reports/$key: raw=${c.value}", t)
                        null
                    }
                    report?.let { key to it }
                }.toMap()
                Log.d(TAG, "crowd_reports onDataChange: ${map.size} entries")
                trySend(map)
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "crowd_reports onCancelled: ${error.message}", error.toException())
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose {
            Log.d(TAG, "observeAllCrowdReports: detaching listener")
            ref.removeEventListener(listener)
        }
    }

    /**
     * Atomically append a crowd report for [trainNumber] using a Firebase transaction.
     * Maintains a running weighted average:
     *   newScore = (oldScore * oldCount + level.weight) / (oldCount + 1)
     */
    suspend fun submitCrowdReport(trainNumber: String, level: CrowdLevel) =
        suspendCancellableCoroutine<Unit> { cont ->
            val ref = db.getReference("crowd_reports").child(trainNumber)
            ref.runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val cur = try {
                        currentData.getValue(CrowdReport::class.java)
                    } catch (_: Throwable) { null } ?: CrowdReport()
                    val newCount = cur.reportCount + 1
                    val newScore = ((cur.densityScore * cur.reportCount) + level.weight) / newCount
                    currentData.value = mapOf(
                        "density_score" to newScore,
                        "report_count" to newCount,
                        "last_updated" to System.currentTimeMillis()
                    )
                    return Transaction.success(currentData)
                }
                override fun onComplete(error: DatabaseError?, committed: Boolean, snap: DataSnapshot?) {
                    if (error != null) {
                        Log.e(TAG, "submitCrowdReport($trainNumber, $level) failed", error.toException())
                        if (cont.isActive) cont.resumeWithException(error.toException())
                    } else {
                        Log.d(TAG, "submitCrowdReport($trainNumber, $level) committed=$committed")
                        if (cont.isActive) cont.resume(Unit)
                    }
                }
            })
        }

    /**
     * Live stream of every platform ping aggregate under /platform_pings.
     * Emits Map<trainNumber, PlatformPing> on every change so cards re-render live.
     */
    fun observeAllPings(): Flow<Map<String, PlatformPing>> = callbackFlow {
        val ref = db.getReference("platform_pings")
        Log.d(TAG, "observeAllPings: attaching listener at /platform_pings")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val map = snapshot.children.mapNotNull { c ->
                    val key = c.key ?: return@mapNotNull null
                    val ping = try {
                        c.getValue(PlatformPing::class.java)
                    } catch (t: Throwable) {
                        Log.e(TAG, "  failed to parse platform_pings/$key: raw=${c.value}", t)
                        null
                    }
                    ping?.let { key to it }
                }.toMap()
                Log.d(TAG, "platform_pings onDataChange: ${map.size} entries")
                trySend(map)
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "platform_pings onCancelled: ${error.message}", error.toException())
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose {
            Log.d(TAG, "observeAllPings: detaching listener")
            ref.removeEventListener(listener)
        }
    }

    /**
     * Atomically increment ping_count for [trainNumber] and update last_pinged.
     * Stores the platform as [platformNumber] so late-arriving pings can update it too.
     */
    suspend fun submitPing(trainNumber: String, platformNumber: Int) =
        suspendCancellableCoroutine<Unit> { cont ->
            val ref = db.getReference("platform_pings").child(trainNumber)
            ref.runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val cur = try {
                        currentData.getValue(PlatformPing::class.java)
                    } catch (_: Throwable) { null } ?: PlatformPing()
                    currentData.value = mapOf(
                        "platform_number" to platformNumber,
                        "ping_count" to (cur.pingCount + 1),
                        "last_pinged" to System.currentTimeMillis()
                    )
                    return Transaction.success(currentData)
                }
                override fun onComplete(error: DatabaseError?, committed: Boolean, snap: DataSnapshot?) {
                    if (error != null) {
                        Log.e(TAG, "submitPing($trainNumber, $platformNumber) failed", error.toException())
                        if (cont.isActive) cont.resumeWithException(error.toException())
                    } else {
                        Log.d(TAG, "submitPing($trainNumber, $platformNumber) committed=$committed")
                        if (cont.isActive) cont.resume(Unit)
                    }
                }
            })
        }

    suspend fun submitPlatformPing(stationCode: String, trainNumber: String, platform: Int, uid: String) {
        val ref = db.getReference("platform_pings").child(stationCode).child(trainNumber)
        val snap = ref.get().await()
        val current = snap.child("ping_count").getValue(Int::class.java) ?: 0
        val updates = mapOf<String, Any>(
            "platform_number" to platform,
            "ping_count" to (current + 1),
            "last_pinged" to System.currentTimeMillis(),
            "contributors/$uid" to true
        )
        ref.updateChildren(updates).await()
    }
}
