package org.dndassistant

import io.grpc.Server
import io.grpc.ServerBuilder

fun main() {
    val grpcServer: Server = ServerBuilder.forPort(8000)
        .addService(SpeechServiceImpl())
        .build()
    println("starting grpc server on port 8000")
    grpcServer.start()

    println("starting grpc-web server on port 8001")
    GrpcWebProxy().start(8001, grpcServer)

    grpcServer.awaitTermination()
}
