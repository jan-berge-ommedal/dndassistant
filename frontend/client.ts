import {createGrpcWebTransport} from "@connectrpc/connect-web";
import { QueryClient } from "@tanstack/react-query";
import {createClient} from "@connectrpc/connect";
import {SpeechService} from "./gen/speech_pb";

export const grpcTransport = createGrpcWebTransport({
    baseUrl: "http://localhost:8001",
});

export const speechClient = createClient(SpeechService, grpcTransport)


export const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            throwOnError: true
        }
    },
});