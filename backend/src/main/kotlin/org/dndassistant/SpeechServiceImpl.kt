package org.dndassistant

import PingRequest
import PingResponse
import SpeechEvent
import SpeechRequest
import SpeechResponse
import SpeechServiceGrpcKt
import SubscribeRequest
import kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow


class SpeechServiceImpl : SpeechServiceGrpcKt.SpeechServiceCoroutineImplBase(){
    private val flow = MutableSharedFlow<SpeechEvent>(
        replay = 10,
        onBufferOverflow = DROP_OLDEST
    )

    override suspend fun speech(request: SpeechRequest): SpeechResponse {
        val speech = request.speech
        println(speech)
        flow.emit(SpeechEvent.newBuilder().setSpeech(speech).build())
        return SpeechResponse.getDefaultInstance()
    }

    override fun subscribe(request: SubscribeRequest): Flow<SpeechEvent> {
        return flow
    }

    override suspend fun ping(request: PingRequest): PingResponse {
        return PingResponse.newBuilder().setMessage("pong").build()
    }

}