import {useQuery, experimental_streamedQuery as streamedQuery } from '@tanstack/react-query'
import {speechClient} from "../client.ts";

export function Log() {
    const { data } = useQuery({
        queryKey: ['log'],
        queryFn: streamedQuery({
            streamFn: ()=> speechClient.subscribe({}),
        }),
    })

    return <>
        {data?.map(e=> <div>{e.speech}</div>)}
    </>
}