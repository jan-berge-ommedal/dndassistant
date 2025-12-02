import './App.css'
import {Layout} from "./layout/Layout.tsx";
import {Log} from "./log/Log.tsx";
import {TransportProvider} from "@connectrpc/connect-query";
import {grpcTransport, queryClient} from "./client.ts";
import {QueryClientProvider} from "@tanstack/react-query";
import {Ping} from "./Ping.tsx";

function App() {
    return (
        <TransportProvider transport={grpcTransport}>
            <QueryClientProvider client={queryClient}>
                <Layout>
                    <Ping />
                    <Log/>
                </Layout>
            </QueryClientProvider>
        </TransportProvider>
    )
}

export default App
