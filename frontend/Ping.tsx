import { useQuery } from "@connectrpc/connect-query";
import {ping} from "./gen/speech-SpeechService_connectquery";

export function Ping() {
    const { data, status } = useQuery(ping,{
        message: "ping"
    })
    return <div>Ping: status={status}, message={ data?.message}</div>
}