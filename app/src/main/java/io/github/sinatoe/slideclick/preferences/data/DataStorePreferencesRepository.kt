package io.github.sinatoe.slideclick.preferences.data

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import io.github.sinatoe.slideclick.preferences.domain.Preferences
import io.github.sinatoe.slideclick.preferences.domain.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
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
)

class DataStorePreferencesRepository(
    private val context: Context,
    coroutineScope: CoroutineScope,
) : PreferencesRepository {
    private val _data = MutableStateFlow(Preferences.Default)
    override val data: StateFlow<Preferences> = _data.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    override val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    init {
        coroutineScope.launch {
            context.preferencesDataStore.data
                .map { it.toPreferences() }
                .collect { preferences ->
                    _data.value = preferences
                    _isReady.value = true
                }
        }
    }

    override suspend fun update(transform: (Preferences) -> Preferences) {
        context.preferencesDataStore.updateData {
            transform(it.toPreferences()).toPreferencesProto()
        }
    }
}
