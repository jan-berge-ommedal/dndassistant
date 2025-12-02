package org.dndassistant

import io.grpc.*
import io.grpc.internal.TransportFrameUtil
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer.allocate
import java.nio.charset.StandardCharsets.US_ASCII

private const val TRAILER_FRAME = -128

class GrpcWebProxy {

    fun start(port: Int, grpcServer: Server) {
        val services = grpcServer.services.associateBy(
            { it.serviceDescriptor.name },
            { serviceDefinition ->
                serviceDefinition.methods.associateBy { methodDefinition ->
                    methodDefinition.methodDescriptor.bareMethodName
                }
            }
        )
        embeddedServer(Netty, port = port, host = "127.0.0.1", module = {
            routing {
                options("{...}") {
                    call.response.header("Access-Control-Allow-Origin", "*")
                    call.response.header("Access-Control-Allow-Headers", "content-type,x-user-agent,x-grpc-web")
                    call.respond("")
                }
                post("/{serviceName}/{operationName}") {
                    call.response.header("Access-Control-Allow-Origin", "*")

                    val serviceName = call.parameters["serviceName"]
                    val operationName = call.parameters["operationName"]
                    val operation = services[serviceName]?.get(operationName)
                    if (operation != null) {
                        GrpcWebCall(call, operation).executeCall()
                    } else {
                        call.respond(404)
                    }
                }
            }
        }).start(wait = true)
    }

    class Frame(val type: Int, val payload: ByteArray)

    class GrpcWebCall<REQ,  RES  >(
        private val call: ApplicationCall,
        private val serviceMethodDefinition: ServerMethodDefinition<REQ,RES>,
        private val frameChannel: Channel<Frame> = Channel(),
    ) : ServerCall<REQ?, RES?>() {

        suspend fun executeCall() {
            val receiveStream = call.receiveStream()
            receiveStream.readNBytes(5)
            val request = serviceMethodDefinition.methodDescriptor.requestMarshaller.parse(receiveStream)

            val serverCallListener = serviceMethodDefinition.serverCallHandler.startCall(this, Metadata())
            serverCallListener.onMessage(request)
            serverCallListener.onHalfClose()

            call.respondOutputStream(status=HttpStatusCode.OK) {
                frameChannel.consumeEach { frame ->
                    val binaryFrameSize = allocate(Int.SIZE_BYTES).putInt(frame.payload.size).array()
                    write(frame.type)
                    write(binaryFrameSize)
                    write(frame.payload)
                    flush()
                    if (frame.type == TRAILER_FRAME) {
                        frameChannel.cancel()
                    }
                }
            }
        }

        override fun request(numMessages: Int) {}

        override fun sendHeaders(headers: Metadata) {}

        override fun sendMessage(message: RES?) {
            sendFrame(0, serviceMethodDefinition.methodDescriptor.responseMarshaller
                .stream(message)
                .use(InputStream::readAllBytes)
            )
        }

        override fun close(status: Status, trailers: Metadata) {
            sendFrame(TRAILER_FRAME, ByteArrayOutputStream().use { out ->
                val trailers = Metadata()
                trailers.put(InternalStatus.CODE_KEY, status)
                status.description?.let { trailers.put(InternalStatus.MESSAGE_KEY, it) }

                TransportFrameUtil.toHttp2Headers(trailers).forEachIndexed { index, http2Headers ->
                    out.write(http2Headers)
                    out.write((if (index % 2 == 0) {
                        ": "
                    } else {
                        "\r\n"
                    }).toByteArray(US_ASCII))
                }
                out.toByteArray()
            })
        }

        private fun sendFrame(frameType: Int, payload: ByteArray) {
            runBlocking { frameChannel.send(Frame(frameType, payload)) }
        }

        override fun isCancelled(): Boolean {
            throw UnsupportedOperationException()
        }

        override fun getMethodDescriptor(): MethodDescriptor<REQ?, RES?> {
            return serviceMethodDefinition.methodDescriptor
        }
    }
}


