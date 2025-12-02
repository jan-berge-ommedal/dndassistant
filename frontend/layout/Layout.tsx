
import logo from "./logo.png"
import type {ReactNode} from "react";


export function Layout({children}:{children:ReactNode}) {
    return <div>
        <div className="border-b p-4">
            <img src={logo} alt="logo" className="h-48" />
        </div>
        <div className="p-8">
            {children}
        </div>
    </div>
}