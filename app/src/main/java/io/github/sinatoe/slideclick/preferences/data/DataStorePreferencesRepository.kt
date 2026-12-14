package io.github.sinatoe.slideclick.preferences.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStore
import io.github.sinatoe.slideclick.preferences.domain.Preferences
import io.github.sinatoe.slideclick.preferences.domain.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.protobuf.ProtoBuf
import java.io.InputStream
import java.io.OutputStream

@OptIn(ExperimentalSerializationApi::class)
private val Context.preferencesDataStore by dataStore(
    fileName = "preferences.pb",
    serializer = object : Serializer<PreferencesProto> {
        override val defaultValue: PreferencesProto = Preferences.Default.toPreferencesProto()

        override suspend fun readFrom(input: InputStream): PreferencesProto =
            try {
                ProtoBuf.decodeFromByteArray(
                    deserializer = PreferencesProto.serializer(),
                    bytes = input.readBytes(),
                )
            } catch (e: SerializationException) {
                throw CorruptionException("Cannot read PreferencesProto", e)
            }

        override suspend fun writeTo(t: PreferencesProto, output: OutputStream) {
            output.write(
                ProtoBuf.encodeToByteArray(
                    serializer = PreferencesProto.serializer(),
                    value = t,
                ),
            )
        }
    },
    corruptionHandler = ReplaceFileCorruptionHandler {
        Preferences.Default.toPreferencesProto()
    },
)

class DataStorePreferencesRepository(
    private val context: Context,
    coroutineScope: CoroutineScope,
) : PreferencesRepository {
    private val preferences = context.preferencesDataStore.data
        .map { it.toPreferences() }
        .shareIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            replay = 1,
        )

    override val data: StateFlow<Preferences> = preferences
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = Preferences.Default,
        )

    override val isReady: StateFlow<Boolean> = preferences
        .take(1)
        .map { true }
        .stateIn(
            scope = coroutineScope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )

    override suspend fun update(transform: (Preferences) -> Preferences) {
        context.preferencesDataStore.updateData {
            transform(it.toPreferences()).toPreferencesProto()
        }
    }
}
